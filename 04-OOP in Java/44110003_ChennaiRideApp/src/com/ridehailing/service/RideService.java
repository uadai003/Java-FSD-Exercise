package com.ridehailing.service;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.time.*;
import com.ridehailing.notification.*;
public final class RideService {
    private final SimulatedClock clock;
    private final List<Captain> captains;
    private final List<Ride> rides=new ArrayList<>();
    private final List<Notifier> notifiers;
    private final Random random;
    private final FareService fare=new FareService();
    private final MatchingService matching;
    private final PaymentService payment;
    public RideService(SimulatedClock c,List<Captain> caps,List<Notifier> n,Random r,EarningsService e){
        clock=c;
        captains=caps;
        notifiers=n;
        random=r;
        matching=new MatchingService(caps);
        payment=new PaymentService(e,r);
    }
    public List<Ride> rides(){
        return List.copyOf(rides);
    }
    private void notify(Ride r,RideEvent e){
        for(Notifier n:notifiers)if(n.handles(e)){
            n.notify(r.request().customer(),e,r.toString());
            if(r.captain()!=null)n.notify(r.captain(),e,r.toString());
        }
    }
    public Vehicle sample(VehicleType t){
        return switch(t){
            case BIKE->new Bike("TN-09-A-0001","Bike");
            case AUTO->new Auto("TN-09-A-0002","Auto");
            case CAB_ECONOMY->new CabEconomy("TN-09-A-0003","Economy");
            case CAB_PREMIUM->new CabPremium("TN-09-A-0004","Premium");
        }
        ;
    }
    public FareEstimate estimate(Location a,Location b,VehicleType t){
        int supply=(int)captains.stream().filter(c->c.getStatus().canReceiveOffers()&&c.getVehicle().getType()==t&&c.getLocation().isWithinKm(a,7.5)).count();
        int open=(int)rides.stream().filter(r->r.getStatus()==RideStatus.REQUESTED&&r.request().pickup().isWithinKm(a,7.5)).count();
        return fare.estimate(sample(t),a,b,clock.now(),fare.surge(ServiceArea.peak(clock.now()),ServiceArea.hotspot(a),open,supply));
    }
    public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int n)throws RideHailingException{
        return bookRide(c,a,b,t,n,PaymentMethod.CASH);
    }
    public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int n,PaymentMethod m)throws RideHailingException{
        return bookRide(c,a,b,t,n,m,null);
    }
    public Ride bookRide(Customer c,Location a,Location b,VehicleType t,int n,PaymentMethod m,String coupon)throws RideHailingException{
        if(!ServiceArea.contains(a)||!ServiceArea.contains(b))throw new OutOfServiceAreaException("Outside Chennai");
        double km=a.distanceTo(b);
        if(km<.5||km>60||!t.canCarry(n)||!a.isWithinKm(c.getLocation(),1)||coupon!=null&&(!coupon.equals("FIRSTRIDE")||c.used(coupon)))throw new InvalidBookingException("Invalid trip, seats, pickup or coupon");
        for(Ride r:c.getRideHistory()){
            if(r.getStatus().active())throw new ActiveRideExistsException("Active ride exists");
            if(r.getStatus()==RideStatus.PAYMENT_PENDING)throw new PaymentPendingException("Pay previous ride first");
        }
        Ride r=new Ride(new RideRequest(c,a,b,t,n,m,coupon,clock.now()),estimate(a,b,t),random);
        rides.add(r);
        c.addRide(r);
        try{
            matching.dispatch(r,clock.now());
            notify(r,RideEvent.CAPTAIN_ASSIGNED);
        }
        catch(NoCaptainAvailableException e){
            notify(r,RideEvent.RIDE_CANCELLED);
            throw e;
        }
        return r;
    }
    public void arrive(Ride r)throws RideHailingException{
        if(clock.now().isBefore(r.eta()))throw new InvalidRideStatusException("Too early");
        r.captain().reachPickup(r.request().pickup());
        r.markArrived(clock.now());
        notify(r,RideEvent.CAPTAIN_ARRIVED);
    }
    public long minutes(Ride r,Location a,Location b){
        return r.captain().getVehicle().travelMinutes(a.distanceTo(b),ServiceArea.peak(clock.now()),ServiceArea.congested(a)||ServiceArea.congested(b));
    }
    public void start(Ride r,int otp)throws RideHailingException{
        try{
            r.start(otp,clock.now(),minutes(r,r.request().pickup(),r.drop()));
            notify(r,RideEvent.RIDE_STARTED);
        }
        catch(InvalidOtpException e){
            if(r.getStatus()==RideStatus.CANCELLED)notify(r,RideEvent.RIDE_CANCELLED);
            throw e;
        }
    }
    public void cancel(Ride r,boolean noShow)throws RideHailingException{
        Money fee=Money.ZERO;
        if(noShow){
            if(r.getStatus()!=RideStatus.CAPTAIN_ARRIVED||Duration.between(r.arrived(),clock.now()).toMinutes()<5)throw new InvalidRideStatusException("Wait five minutes");
            fee=r.request().type().noShowFee();
        }
        else if(r.getStatus()==RideStatus.CAPTAIN_ARRIVED||r.getStatus()==RideStatus.CAPTAIN_ASSIGNED&&Duration.between(r.assigned(),clock.now()).toMinutes()>2)fee=r.request().type().lateFee();
        CancellationReason reason=noShow?CancellationReason.CUSTOMER_NO_SHOW:CancellationReason.CUSTOMER_CHANGED_PLANS;
        r.cancel(reason,reason.party(),fee,clock.now());
        notify(r,RideEvent.RIDE_CANCELLED);
    }
    public void finish(Ride r,boolean early)throws RideHailingException{
        if(early)r.endEarly(clock.now());
        else r.reachDestination(clock.now());
        Money old=Money.ZERO;
        for(OutstandingFee f:r.request().customer().fees())old=old.plus(f.amount());
        int h=r.started().getHour();
        r.prepareReceipt(fare.receipt(r.captain().getVehicle(),r.actualDistanceKm(),Duration.between(r.started(),clock.now()).toMinutes(),Duration.between(r.arrived(),r.started()).toMinutes(),r.estimate().surge(),h>=23||h<5,r.request().coupon(),old));
        pay(r,r.request().payment());
    }
    public void pay(Ride r,PaymentMethod m)throws RideHailingException{
        payment.pay(r,m,clock.now());
        notify(r,r.getStatus()==RideStatus.COMPLETED?RideEvent.PAYMENT_SUCCESS:RideEvent.PAYMENT_FAILED);
        if(r.getStatus()==RideStatus.COMPLETED)notify(r,RideEvent.RIDE_COMPLETED);
    }
}
