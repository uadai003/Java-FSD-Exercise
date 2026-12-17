package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public final class Auto extends Vehicle {
    public Auto(String r,String m){
        this(r,m,"White");
    }
    public Auto(String r,String m,String c){
        super(r,m,c);
    }
    public VehicleType getType(){
        return VehicleType.AUTO;
    }
    public Money baseFare(){
        return Money.of(25);
    }
    public Money perKmRate(){
        return Money.of(11);
    }
    public Money perMinuteRate(){
        return Money.of("1");
    }
    public Money minimumFare(){
        return Money.of(35);
    }
    public int seatCapacity(){
        return 3;
    }
    public int averageSpeedKmph(){
        return 30;
    }
    public int peakSpeedKmph(){
        return 22;
    }
}
