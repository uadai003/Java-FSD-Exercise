package com.ridehailing.check;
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
import com.ridehailing.app.*;
public final class SelfCheck {
    private static int pass,fail;
    private static void check(String n,boolean ok){
        System.out.println((ok?"PASS ":"FAIL ")+n);
        if(ok)pass++;
        else fail++;
    }
    interface Action{
        void run()throws Exception;
    }
    private static void expect(String n,Class<?> type,Action a){
        try{
            a.run();
            check(n,false);
        }
        catch(Exception e){
            check(n,type.isInstance(e));
        }
    }
    public static void main(String[] args)throws Exception{
        FareService f=new FareService();
        Bike b=new Bike("TN-09-A-1234","Bike");
        check("1 rounding",Money.of("10.005").equals(Money.of("10.01")));
        expect("2 negative",IllegalArgumentException.class,()->Money.of(10).minus(Money.of(20)));
        expect("3 plate",IllegalArgumentException.class,()->new Bike("KA-01-AB-1234","Bike"));
        check("4 minimum",b.calculateBaseFare(1,3).equals(Money.of(25)));
        check("5 example 1",f.receipt(new CabEconomy("TN-09-A-1234","Cab"),10,25,0,1,false,null,Money.ZERO).total().equals(Money.of("238.88")));
        FareReceipt ex=f.receipt(new Auto("TN-09-A-1234","Auto"),8,20,6,1.2,true,"FIRSTRIDE",Money.of(25));
        check("6 example 2",ex.total().equals(Money.of(178)));
        check("7 surge",f.surge(true,true,4,2)==1.8);
        check("8 zero supply",f.surge(false,false,0,0)==1.5);
        ChennaiWorld w=new ChennaiWorld();
        RideService s=w.service();
        Ride r=w.book(0,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        expect("9 active",ActiveRideExistsException.class,()->w.book(0,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null));
        expect("10 seats",InvalidBookingException.class,()->s.bookRide(w.customers().get(1),EGMORE,T_NAGAR,VehicleType.AUTO,4));
        expect("11 start before arrival",InvalidRideStatusException.class,()->s.start(r,0));
        expect("19 busy offline",CaptainBusyException.class,()->r.captain().goOffline());
        expect("22 private OTP",IllegalArgumentException.class,()->r.revealOtpTo(w.customers().get(1)));
        expect("23 history immutable",UnsupportedOperationException.class,()->w.customers().get(0).getRideHistory().add(r));
        w.arrive(r);
        w.start(r);
        expect("12 cancel in progress",InvalidRideStatusException.class,()->s.cancel(r,false));
        r.changeDestination(KOYAMBEDU,w.clock().now(),20);
        expect("14 second destination",InvalidRideStatusException.class,()->r.changeDestination(T_NAGAR,w.clock().now(),10));
        w.finish(r);
        expect("17 duplicate payment",InvalidRideStatusException.class,()->s.pay(r,PaymentMethod.CASH));
        w.reposition(EGMORE);
        Ride q=w.book(1,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        s.cancel(q,false);
        check("15 free cancel",q.fee().isZero());
        expect("20 rating cancelled",InvalidRideStatusException.class,()->q.rate(true,5));
        Ride z=w.book(1,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        w.arrive(z);
        for(int i=0;i<3;i++)expect("OTP attempt "+(i+1),InvalidOtpException.class,()->s.start(z,0));
        check("13 auto cancel",z.getStatus()==RideStatus.CANCELLED&&z.reason()==CancellationReason.OTP_FAILED&&z.fee().isZero());
        Customer c=new Customer("Test","+91 98401 23456",EGMORE,"a@b");
        c.topUpWallet(Money.of(50));
        expect("16 wallet failure",InsufficientWalletBalanceException.class,()->new WalletPayment(c).pay(Money.of("238.88")));
        check("16 wallet unchanged",c.getWalletBalance().equals(Money.of(50)));
        Captain cap=w.captains().get(6);
        cap.addDues(Money.of(50));
        check("18 cash blocked",new MatchingService(w.captains()).ineligibilityReason(cap,new RideRequest(c,EGMORE,T_NAGAR,VehicleType.CAB_PREMIUM,1,PaymentMethod.CASH,null,w.clock().now()),w.clock().now())!=null);
        check("21 SMS filter",!new SmsNotifier(new NotificationLog()).handles(RideEvent.RIDE_STARTED));
        check("24 money equality",Money.of(20).equals(Money.of(20)));
        check("25 books balanced",w.earnings().isBalanced());
        check("26 example 3 split",ex.rideAmount().minus(ex.rideAmount().percent(20)).equals(Money.of("115.62"))&&ex.total().minus(Money.of("115.62")).equals(Money.of("62.38")));
        System.out.println("Checks: "+pass+" PASS, "+fail+" FAIL");
        if(fail>0)throw new AssertionError("Checks failed");
    }
}
