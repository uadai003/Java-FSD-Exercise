package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public abstract class Vehicle {
    private final String registrationNumber,model,colour;
    protected Vehicle(String r,String m){
        this(r,m,"White");
    }
    protected Vehicle(String r,String m,String c){
        if(!r.matches("TN-\\d{2}-[A-Z]{1,2}-\\d{4}"))throw new IllegalArgumentException("Invalid TN plate");
        registrationNumber=r;
        model=m;
        colour=c;
    }
    public abstract VehicleType getType();
    public abstract Money baseFare();
    public abstract Money perKmRate();
    public abstract Money perMinuteRate();
    public abstract Money minimumFare();
    public abstract int seatCapacity();
    public abstract int averageSpeedKmph();
    public abstract int peakSpeedKmph();
    public final Money calculateBaseFare(double km,long min){
        return baseFare().plus(perKmRate().times(km)).plus(perMinuteRate().times(min)).max(minimumFare());
    }
    public long travelMinutes(double km,boolean peak,boolean congested){
        return Math.max(1,(long)Math.ceil(km*60/(peak?peakSpeedKmph()*(congested?.6:1):averageSpeedKmph())));
    }
    public boolean equals(Object o){
        return o instanceof Vehicle v&&registrationNumber.equals(v.registrationNumber);
    }
    public int hashCode(){
        return registrationNumber.hashCode();
    }
    public String toString(){
        return registrationNumber+" "+model+" "+colour;
    }
}
