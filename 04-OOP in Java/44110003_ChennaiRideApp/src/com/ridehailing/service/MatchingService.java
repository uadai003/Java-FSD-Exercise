package com.ridehailing.service;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.time.*;
public final class MatchingService {
    private final List<Captain> captains;
    public MatchingService(List<Captain> c){
        captains=c;
    }
    public String ineligibilityReason(Captain c,RideRequest r,LocalDateTime now){
        if(!c.getStatus().canReceiveOffers())return "offline or busy";
        if(c.freeSince().isAfter(now))return "not free yet";
        if(c.getVehicle().getType()!=r.type())return "wrong vehicle";
        if(!c.getLocation().isWithinKm(r.pickup(),7.5))return "too far";
        if(r.payment()==PaymentMethod.CASH&&c.getDuesOwed().isGreaterThan(Money.of(500)))return "blocked for cash rides";
        return null;
    }
    public void dispatch(Ride r,LocalDateTime now)throws RideHailingException{
        int rejects=0;
        for(Captain c:captains.stream().sorted(Comparator.comparingDouble((Captain c)->c.getLocation().distanceTo(r.request().pickup())).thenComparing(Captain::getId)).toList()){
            if(ineligibilityReason(c,r.request(),now)!=null)continue;
            boolean yes=c.offer(r.request().pickup().distanceTo(r.drop()));
            System.out.println("Offer "+c+": "+(yes?"accepted":"rejected"));
            if(yes){
                long m=c.getVehicle().travelMinutes(c.getLocation().distanceTo(r.request().pickup()),ServiceArea.peak(now),ServiceArea.congested(r.request().pickup()));
                r.assignCaptain(c,now,now.plusMinutes(m));
                return;
            }
            if(++rejects==3)break;
        }
        r.cancel(CancellationReason.NO_CAPTAIN_AVAILABLE,CancellationReason.Party.SYSTEM,Money.ZERO,now);
        throw new NoCaptainAvailableException("No captain available");
    }
}
