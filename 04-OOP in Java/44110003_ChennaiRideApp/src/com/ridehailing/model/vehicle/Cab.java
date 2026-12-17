package com.ridehailing.model.vehicle;
public abstract class Cab extends Vehicle {
    protected Cab(String r,String m){
        super(r,m);
    }
    protected Cab(String r,String m,String c){
        super(r,m,c);
    }
    public int averageSpeedKmph(){
        return 40;
    }
    public int peakSpeedKmph(){
        return 32;
    }
    public abstract int luggageCapacity();
    public boolean hasAirConditioning(){
        return true;
    }
    public String toString(){
        return super.toString()+" AC";
    }
}
