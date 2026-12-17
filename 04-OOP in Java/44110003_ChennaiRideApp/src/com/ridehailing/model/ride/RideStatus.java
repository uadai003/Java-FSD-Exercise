package com.ridehailing.model.ride;
public enum RideStatus {
    REQUESTED(true),CAPTAIN_ASSIGNED(true),CAPTAIN_ARRIVED(true),IN_PROGRESS(true),PAYMENT_PENDING(false),COMPLETED(false),CANCELLED(false);
    private final boolean active;
    RideStatus(boolean a){
        active=a;
    }
    public boolean active(){
        return active;
    }
    public boolean canBeCancelled(){
        return active&&this!=IN_PROGRESS;
    }
    public String label(){
        return name().replace('_',' ');
    }
}
