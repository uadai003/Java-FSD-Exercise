package com.ridehailing.time;
import java.time.*;
public final class SimulatedClock {
    private LocalDateTime now;
    public SimulatedClock(LocalDateTime t){
        now=t;
    }
    public LocalDateTime now(){
        return now;
    }
    public void advance(long m){
        if(m<0)throw new IllegalArgumentException();
        now=now.plusMinutes(m);
    }
    public void advanceTo(LocalDateTime t){
        if(t.isBefore(now))throw new IllegalArgumentException();
        now=t;
    }
}
