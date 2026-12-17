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
public final class EarningsService {
    public static final int COMMISSION_PERCENT=20;
    public static final class DayEarnings {
        private Money earnings=Money.ZERO;
        public Money earnings(){
            return earnings;
        }
    }
    private final Map<String,DayEarnings> records=new TreeMap<>();
    private Money paid=Money.ZERO,commission=Money.ZERO,gst=Money.ZERO,cash=Money.ZERO,digital=Money.ZERO;
    private Money credit(Captain c,Money amount){
        Money cut=amount.percent(COMMISSION_PERCENT),net=amount.minus(cut);
        commission=commission.plus(cut);
        DayEarnings d=records.computeIfAbsent(c.getId(),k->new DayEarnings());
        d.earnings=d.earnings.plus(net);
        return net;
    }
    public void record(Ride r,PaymentMethod m){
        FareReceipt f=r.receipt();
        Money net=credit(r.captain(),f.rideAmount());
        for(OutstandingFee fee:r.request().customer().fees()){
            Money x=credit(fee.captain(),fee.amount());
            if(fee.captain().equals(r.captain()))net=net.plus(x);
        }
        paid=paid.plus(f.total());
        gst=gst.plus(f.gst());
        if(m.digital())digital=digital.plus(f.total());
        else{
            cash=cash.plus(f.total());
            r.captain().addDues(f.total().minus(net));
        }
    }
    public boolean isBalanced(){
        Money e=Money.ZERO;
        for(DayEarnings d:records.values())e=e.plus(d.earnings);
        return paid.equals(e.plus(commission).plus(gst))&&paid.equals(cash.plus(digital));
    }
    public void report(){
        records.forEach((k,v)->System.out.println(k+" earnings "+v.earnings));
        System.out.println("Paid "+paid+" | Commission "+commission+" | GST "+gst+" | Cash "+cash+" | Digital "+digital);
        System.out.println("Books balanced: "+(isBalanced()?"YES":"NO"));
    }
}
