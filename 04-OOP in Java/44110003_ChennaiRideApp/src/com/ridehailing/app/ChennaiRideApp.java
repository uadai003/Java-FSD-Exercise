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
public final class ChennaiRideApp {
    private static void heading(String s){
        System.out.println("\n=== "+s+" ===");
    }
    public static void main(String[] args)throws Exception{
        ChennaiWorld w=new ChennaiWorld();
        RideService s=w.service();
        var clock=w.clock();
        clock.advance(40);
        heading("1 Fare estimates");
        for(VehicleType t:VehicleType.values())System.out.println(s.estimate(EGMORE,TAMBARAM,t));
        heading("2 Wallet happy path");
        Ride r=w.book(0,VehicleType.CAB_ECONOMY,PaymentMethod.WALLET,TAMBARAM,null);
        w.arrive(r);
        w.start(r);
        w.finish(r);
        System.out.println(r.timelineAsText());
        heading("3 Rejections");
        r=w.book(1,VehicleType.BIKE,PaymentMethod.CASH,T_NAGAR,null);
        w.arrive(r);
        w.start(r);
        w.finish(r);
        heading("4 Late cancellation");
        w.reposition(EGMORE);
        r=w.book(2,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        clock.advance(4);
        s.cancel(r,false);
        System.out.println("Carried fee "+r.fee());
        heading("5 No show");
        r=w.book(2,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        w.arrive(r);
        clock.advance(5);
        s.cancel(r,true);
        System.out.println("Carried fee "+r.fee());
        heading("6 OTP attempts");
        r=w.book(2,VehicleType.AUTO,PaymentMethod.WALLET,T_NAGAR,null);
        w.arrive(r);
        for(int i=0;i<2;i++)try{
            s.start(r,0);
        }
        catch(InvalidOtpException e){
            System.out.println(e.getMessage());
        }
        w.start(r);
        w.finish(r);
        w.reposition(EGMORE);
        r=w.book(3,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        w.arrive(r);
        for(int i=0;i<3;i++)try{
            s.start(r,0);
        }
        catch(InvalidOtpException e){
            System.out.println(e.getMessage());
        }
        System.out.println(r+" "+r.reason());
        heading("7 Destination change and early end");
        w.reposition(T_NAGAR);
        r=w.book(1,VehicleType.AUTO,PaymentMethod.CASH,EGMORE,null);
        w.arrive(r);
        w.start(r);
        clock.advance(2);
        r.changeDestination(KOYAMBEDU,clock.now(),s.minutes(r,r.currentPosition(clock.now()),KOYAMBEDU));
        w.finish(r);
        w.reposition(KOYAMBEDU);
        r=w.book(1,VehicleType.AUTO,PaymentMethod.CASH,EGMORE,null);
        w.arrive(r);
        w.start(r);
        clock.advance(2);
        s.finish(r,true);
        System.out.println(r.receipt());
        heading("8 UPI failure and retry");
        if(clock.now().getHour()<12)clock.advanceTo(clock.now().withHour(12).withMinute(0));
        w.reposition(T_NAGAR);
        r=w.book(2,VehicleType.AUTO,PaymentMethod.UPI,EGMORE,null);
        w.arrive(r);
        w.start(r);
        w.finish(r);
        try{
            w.book(2,VehicleType.AUTO,PaymentMethod.CASH,T_NAGAR,null);
        }
        catch(PaymentPendingException e){
            System.out.println(e.getMessage());
        }
        s.pay(r,PaymentMethod.CASH);
        heading("9 Cash dues");
        w.reposition(EGMORE);
        r=w.book(3,VehicleType.CAB_PREMIUM,PaymentMethod.CASH,T_NAGAR,null);
        w.arrive(r);
        w.start(r);
        w.finish(r);
        System.out.println("Dues "+r.captain().getDuesOwed());
        w.reposition(T_NAGAR);
        try{
            w.book(3,VehicleType.CAB_PREMIUM,PaymentMethod.CASH,EGMORE,null);
        }
        catch(NoCaptainAvailableException e){
            System.out.println("Blocked captain skipped: "+e.getMessage());
        }
        heading("10 Night coupon");
        clock.advanceTo(clock.now().withHour(23).withMinute(30));
        w.reposition(TAMBARAM);
        r=w.book(0,VehicleType.CAB_ECONOMY,PaymentMethod.WALLET,CHENNAI_AIRPORT,"FIRSTRIDE");
        w.arrive(r);
        w.start(r);
        w.finish(r);
        heading("11 Ratings");
        RatingService ratings=new RatingService(w.captains());
        for(Ride ride:s.rides())if(ride.getStatus()==RideStatus.COMPLETED){
            ratings.rate(ride,true,5);
            ratings.rate(ride,false,5);
        }
        for(Captain c:ratings.leaderboard())System.out.println(c+" rating "+c.getAverageRating());
        System.out.println("Flagged: "+ratings.flaggedCaptains());
        heading("12 Earnings");
        w.earnings().report();
    }
}
