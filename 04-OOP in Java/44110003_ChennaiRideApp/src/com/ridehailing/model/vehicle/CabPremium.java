package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public final class CabPremium extends Cab {
    public CabPremium(String r,String m){
        this(r,m,"White");
    }
    public CabPremium(String r,String m,String c){
        super(r,m,c);
    }
    public VehicleType getType(){
        return VehicleType.CAB_PREMIUM;
    }
    public Money baseFare(){
        return Money.of(80);
    }
    public Money perKmRate(){
        return Money.of(20);
    }
    public Money perMinuteRate(){
        return Money.of("2");
    }
    public Money minimumFare(){
        return Money.of(150);
    }
    public int seatCapacity(){
        return 6;
    }
    public int averageSpeedKmph(){
        return 42;
    }
    public int peakSpeedKmph(){
        return 32;
    }
    public int luggageCapacity(){
        return 4;
    }
}
