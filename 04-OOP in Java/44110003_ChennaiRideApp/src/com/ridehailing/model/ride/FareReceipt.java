package com.ridehailing.model.ride;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
public final class FareReceipt {
    private final Money fare,waiting,surge,night,coupon,previous;
    public FareReceipt(Money f,Money w,Money s,Money n,Money c,Money p){
        fare=f;
        waiting=w;
        surge=s;
        night=n;
        coupon=c;
        previous=p;
    }
    public Money rideAmount(){
        return fare.plus(waiting).plus(surge).plus(night).minus(coupon);
    }
    public Money subtotal(){
        return rideAmount().plus(previous);
    }
    public Money gst(){
        return subtotal().percent(5);
    }
    public Money total(){
        return subtotal().plus(gst());
    }
    public Money coupon(){
        return coupon;
    }
    public String toString(){
        return "Fare "+fare+" | Waiting "+waiting+" | Surge "+surge+" | Night "+night+" | Coupon -"+coupon+" | Previous fees "+previous+" | Subtotal "+subtotal()+" | GST "+gst()+" | Total "+total();
    }
}
