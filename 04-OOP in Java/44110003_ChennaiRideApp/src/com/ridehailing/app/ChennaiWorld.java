package com.ridehailing.app;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.time.*;
import com.ridehailing.service.*;
import com.ridehailing.notification.*;
import static com.ridehailing.model.common.ChennaiPlaces.*;
public final class ChennaiWorld {
    private final SimulatedClock clock=new SimulatedClock(LocalDateTime.of(2026,12,13,8,30));
    private final List<Customer> customers=new ArrayList<>();
    private final List<Captain> captains=new ArrayList<>();
    private final EarningsService earnings=new EarningsService();
    private final NotificationLog log=new NotificationLog();
    private final RideService service;
    public ChennaiWorld()throws RideHailingException{
        for(int i=0;i<4;i++){
            Customer c=new Customer("Customer "+(i+1),"+91 98401 23456",EGMORE,i==2?"user@outage":"user@bank");
            c.topUpWallet(Money.of(5000));
            customers.add(c);
        }
        for(int i=0;i<8;i++){
            Vehicle v=switch(i/2){
                case 0->new Bike("TN-09-A-100"+i,"Bike");
                case 1->new Auto("TN-09-A-100"+i,"Auto");
                case 2->new CabEconomy("TN-09-A-100"+i,"Economy");
                default->new CabPremium("TN-09-A-100"+i,"Premium");
            }
            ;
            Captain c=new Captain("Captain "+(i+1),"+91 98401 23456",i%2==0?EGMORE:CHENNAI_CENTRAL,v,i==0?2:60,i==7?5:0,3,i==6?Money.of(490):Money.ZERO);
            if(i!=7){
                c.verifyKyc();
                c.goOnline(c.getLocation(),clock.now());
            }
            captains.add(c);
        }
        service=new RideService(clock,captains,List.of(new PushNotifier(log),new SmsNotifier(log)),new Random(42),earnings);
    }
    public SimulatedClock clock(){
        return clock;
    }
    public RideService service(){
        return service;
    }
    public List<Customer> customers(){
        return List.copyOf(customers);
    }
    public List<Captain> captains(){
        return List.copyOf(captains);
    }
    public EarningsService earnings(){
        return earnings;
    }
    public void reposition(Location l)throws RideHailingException{
        for(Captain c:captains)if(c.getStatus()==CaptainStatus.AVAILABLE){
            c.goOffline();
            c.goOnline(l,clock.now());
        }
    }
    public Ride book(int i,VehicleType t,PaymentMethod m,Location dest,String coupon)throws RideHailingException{
        Customer c=customers.get(i);
        return service.bookRide(c,c.getLocation(),dest,t,1,m,coupon);
    }
    public void arrive(Ride r)throws RideHailingException{
        clock.advanceTo(r.eta());
        service.arrive(r);
    }
    public void start(Ride r)throws RideHailingException{
        service.start(r,r.revealOtpTo(r.request().customer()));
    }
    public void finish(Ride r)throws RideHailingException{
        clock.advanceTo(r.expected());
        service.finish(r,false);
        System.out.println(r.receipt());
    }
}
