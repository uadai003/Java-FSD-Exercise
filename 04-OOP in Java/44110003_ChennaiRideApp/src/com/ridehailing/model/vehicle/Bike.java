package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public final class Bike extends Vehicle {
    public Bike(String r,String m){
        this(r,m,"White");
    }
    public Bike(String r,String m,String c){
        super(r,m,c);
    }
    public VehicleType getType(){
        return VehicleType.BIKE;
    }
    public Money baseFare(){
        return Money.of(15);
    }
    public Money perKmRate(){
        return Money.of(5);
    }
    public Money perMinuteRate(){
        return Money.of(".50");
    }
    public Money minimumFare(){
        return Money.of(25);
    }
    public int seatCapacity(){
        return 1;
    }
    public int averageSpeedKmph(){
        return 35;
    }
    public int peakSpeedKmph(){
        return 28;
    }
}
