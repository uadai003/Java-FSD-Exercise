package com.ridehailing.model.ride;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
public record FareEstimate(VehicleType type,double distance,long minutes,double surge,Money total){
}
