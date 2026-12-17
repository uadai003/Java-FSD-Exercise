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
public final class FareService {
    public static final int GST_PERCENT=5;
    public double surge(boolean peak,boolean hotspot,int open,int supply){
        double s=1+(peak?.1+(hotspot?.3:0):0)+(supply==0?.5:Math.max(0,.25*(open+1-supply)/supply));
        return Math.min(2,java.math.BigDecimal.valueOf(s).setScale(1,java.math.RoundingMode.HALF_UP).doubleValue());
    }
    public FareReceipt receipt(Vehicle v,double km,long min,long wait,double surge,boolean night,String coupon,Money previous){
        Money f=v.calculateBaseFare(km,min),w=Money.of(Math.max(0,wait-3)),s=f.times(java.math.BigDecimal.valueOf(surge).subtract(java.math.BigDecimal.ONE).doubleValue()),n=night?f.plus(s).percent(20):Money.ZERO,trip=f.plus(w).plus(s).plus(n);
        Money c="FIRSTRIDE".equals(coupon)&&!trip.isLessThan(Money.of(100))?Money.of(50).min(trip.minus(v.minimumFare())):Money.ZERO;
        return new FareReceipt(f,w,s,n,c,previous);
    }
    public FareEstimate estimate(Vehicle v,Location a,Location b,LocalDateTime t,double s){
        double km=a.distanceTo(b);
        long m=v.travelMinutes(km,ServiceArea.peak(t),ServiceArea.congested(a)||ServiceArea.congested(b));
        return new FareEstimate(v.getType(),km,m,s,receipt(v,km,m,0,s,t.getHour()>=23||t.getHour()<5,null,Money.ZERO).total());
    }
}
