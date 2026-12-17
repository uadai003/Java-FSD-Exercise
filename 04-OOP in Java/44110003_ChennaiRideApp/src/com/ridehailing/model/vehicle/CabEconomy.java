package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public final class CabEconomy extends Cab {
    public CabEconomy(String r,String m){
        this(r,m,"White");
    }
    public CabEconomy(String r,String m,String c){
        super(r,m,c);
    }
    public VehicleType getType(){
        return VehicleType.CAB_ECONOMY;
    }
    public Money baseFare(){
        return Money.of(50);
    }
    public Money perKmRate(){
        return Money.of(14);
    }
    public Money perMinuteRate(){
        return Money.of("1.50");
    }
    public Money minimumFare(){
        return Money.of(80);
    }
    public int seatCapacity(){
        return 4;
    }
    public int averageSpeedKmph(){
        return 40;
    }
    public int peakSpeedKmph(){
        return 32;
    }
    public int luggageCapacity(){
        return 2;
    }
}
