package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public enum VehicleType {
    BIKE("Bike",1,20,25),AUTO("Auto",3,30,30),CAB_ECONOMY("Cab Economy",4,30,40),CAB_PREMIUM("Cab Premium",6,30,50);
    private final String label;
    private final int seats,late,noShow;
    VehicleType(String l,int s,int a,int b){
        label=l;
        seats=s;
        late=a;
        noShow=b;
    }
    public boolean canCarry(int n){
        return n>0&&n<=seats;
    }
    public Money lateFee(){
        return Money.of(late);
    }
    public Money noShowFee(){
        return Money.of(noShow);
    }
    public String toString(){
        return label;
    }
}
