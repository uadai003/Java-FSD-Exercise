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
public final class RatingService {
    private final List<Captain> captains;
    public RatingService(List<Captain> c){
        captains=c;
    }
    public void rate(Ride r,boolean side,int stars)throws InvalidRideStatusException{
        r.rate(side,stars);
    }
    public List<Captain> leaderboard(){
        return captains.stream().sorted(Comparator.comparingDouble(Captain::getAverageRating).reversed().thenComparing(Comparator.comparingInt(Captain::getRatingCount).reversed())).toList();
    }
    public List<Captain> flaggedCaptains(){
        return captains.stream().filter(Captain::flagged).toList();
    }
}
