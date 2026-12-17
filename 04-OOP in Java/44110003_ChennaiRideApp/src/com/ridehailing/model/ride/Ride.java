package com.ridehailing.model.ride;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
public final class Ride {
    private static int counter=5000;
    private final String id="RIDE-"+(++counter);
    private final RideRequest request;
    private final int otp;
    private final FareEstimate estimate;
    private RideStatus status=RideStatus.REQUESTED;
    private Captain captain;
    private LocalDateTime assigned,eta,arrived,started,legStart,expected;
    private Location legOrigin,drop;
    private double travelled;
    private boolean changed,reached,customerRated,captainRated;
    private int attempts;
    private FareReceipt receipt;
    private CancellationReason reason;
    private Money fee=Money.ZERO;
    private final List<TimelineEntry> timeline=new ArrayList<>();
    public Ride(RideRequest r,FareEstimate e,Random random){
        request=r;
        estimate=e;
        otp=1000+random.nextInt(9000);
        drop=r.drop();
        legOrigin=r.pickup();
        log(r.requestedTime(),"Requested");
    }
    private void log(LocalDateTime t,String n){
        timeline.add(new TimelineEntry(t,status,n));
    }
    private void require(RideStatus... s)throws InvalidRideStatusException{
        if(!Arrays.asList(s).contains(status))throw new InvalidRideStatusException("Invalid state: "+status);
    }
    public String getId(){
        return id;
    }
    public RideRequest request(){
        return request;
    }
    public RideStatus getStatus(){
        return status;
    }
    public Captain captain(){
        return captain;
    }
    public FareEstimate estimate(){
        return estimate;
    }
    public LocalDateTime eta(){
        return eta;
    }
    public LocalDateTime assigned(){
        return assigned;
    }
    public LocalDateTime arrived(){
        return arrived;
    }
    public LocalDateTime started(){
        return started;
    }
    public LocalDateTime expected(){
        return expected;
    }
    public Location drop(){
        return drop;
    }
    public FareReceipt receipt(){
        return receipt;
    }
    public Money fee(){
        return fee;
    }
    public CancellationReason reason(){
        return reason;
    }
    public void assignCaptain(Captain c,LocalDateTime t,LocalDateTime e)throws RideHailingException{
        require(RideStatus.REQUESTED);
        if(c.getVehicle().getType()!=request.type())throw new InvalidRideStatusException("Wrong vehicle");
        c.acceptRide(id,t);
        captain=c;
        assigned=t;
        eta=e;
        status=RideStatus.CAPTAIN_ASSIGNED;
        log(t,"Assigned "+c);
    }
    public void markArrived(LocalDateTime t)throws InvalidRideStatusException{
        require(RideStatus.CAPTAIN_ASSIGNED);
        if(t.isBefore(eta)||!captain.getLocation().isWithinMeters(request.pickup(),100))throw new InvalidRideStatusException("Not at pickup yet");
        arrived=t;
        status=RideStatus.CAPTAIN_ARRIVED;
        log(t,"Arrived");
    }
    public int revealOtpTo(Customer c){
        if(!request.customer().equals(c))throw new IllegalArgumentException("Private OTP");
        return otp;
    }
    public void start(int code,LocalDateTime t,long minutes)throws RideHailingException{
        require(RideStatus.CAPTAIN_ARRIVED);
        if(code!=otp){
            attempts++;
            if(attempts==3)cancel(CancellationReason.OTP_FAILED,CancellationReason.Party.SYSTEM,Money.ZERO,t);
            throw new InvalidOtpException(3-attempts);
        }
        started=legStart=t;
        expected=t.plusMinutes(minutes);
        status=RideStatus.IN_PROGRESS;
        log(t,"Started");
    }
    private Location position(LocalDateTime t){
        long duration=Math.max(1,Duration.between(legStart,expected).toMinutes());
        double f=Math.max(0,Math.min(1,(double)Duration.between(legStart,t).toMinutes()/duration));
        return legOrigin.pointTowards(drop,f,"Trip position");
    }
    public Location currentPosition(LocalDateTime t){
        return position(t);
    }
    public void changeDestination(Location d,LocalDateTime t,long min)throws RideHailingException{
        require(RideStatus.IN_PROGRESS);
        if(changed||reached||!ServiceArea.contains(d))throw new InvalidRideStatusException("Destination change not allowed");
        Location p=position(t);
        travelled+=legOrigin.distanceTo(p);
        legOrigin=p;
        legStart=t;
        drop=d;
        expected=t.plusMinutes(min);
        changed=true;
        log(t,"Destination changed");
    }
    public void endEarly(LocalDateTime t)throws InvalidRideStatusException{
        require(RideStatus.IN_PROGRESS);
        if(reached)throw new InvalidRideStatusException("Already reached");
        drop=position(t);
        expected=t;
        reachDestination(t);
    }
    public void reachDestination(LocalDateTime t)throws InvalidRideStatusException{
        require(RideStatus.IN_PROGRESS);
        if(reached||t.isBefore(expected))throw new InvalidRideStatusException("Cannot reach yet");
        travelled+=legOrigin.distanceTo(drop);
        reached=true;
        captain.finishRide(drop,t);
        request.customer().arrive(drop);
        log(t,"Reached destination");
    }
    public double actualDistanceKm(){
        return travelled;
    }
    public void prepareReceipt(FareReceipt r)throws InvalidRideStatusException{
        require(RideStatus.IN_PROGRESS);
        if(!reached||receipt!=null)throw new InvalidRideStatusException("Receipt unavailable");
        receipt=r;
    }
    public void complete(PaymentMethod m,LocalDateTime t)throws InvalidRideStatusException{
        require(RideStatus.IN_PROGRESS,RideStatus.PAYMENT_PENDING);
        if(receipt==null)throw new InvalidRideStatusException("No receipt");
        status=RideStatus.COMPLETED;
        log(t,"Paid "+m);
    }
    public void markPaymentPending(LocalDateTime t)throws InvalidRideStatusException{
        require(RideStatus.IN_PROGRESS,RideStatus.PAYMENT_PENDING);
        status=RideStatus.PAYMENT_PENDING;
        log(t,"Payment pending");
    }
    public void cancel(CancellationReason r,CancellationReason.Party p,Money f,LocalDateTime t)throws InvalidRideStatusException{
        if(!status.canBeCancelled()||r.party()!=p)throw new InvalidRideStatusException("Cannot cancel");
        reason=r;
        fee=f;
        status=RideStatus.CANCELLED;
        if(captain!=null){
            captain.finishRide(captain.getLocation(),t);
            if(!f.isZero())request.customer().addFee(new OutstandingFee(captain,f));
        }
        log(t,r.toString());
    }
    public void rate(boolean byCustomer,int stars)throws InvalidRideStatusException{
        require(RideStatus.COMPLETED);
        if(byCustomer?customerRated:captainRated)throw new InvalidRideStatusException("Already rated");
        if(byCustomer){
            captain.receiveRating(stars);
            customerRated=true;
        }
        else{
            request.customer().receiveRating(stars);
            captainRated=true;
        }
    }
    public String timelineAsText(){
        return String.join("\n",timeline.stream().map(Object::toString).toList());
    }
    public boolean equals(Object o){
        return o instanceof Ride r&&id.equals(r.id);
    }
    public int hashCode(){
        return id.hashCode();
    }
    public String toString(){
        return id+" "+status;
    }
}
