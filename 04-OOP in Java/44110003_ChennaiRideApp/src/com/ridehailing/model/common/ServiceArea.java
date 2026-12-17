package com.ridehailing.model.common;
import java.time.*;
import static com.ridehailing.model.common.ChennaiPlaces.*;
public final class ServiceArea {
    public static boolean contains(Location l){
        return l.latitude()>=12.8&&l.latitude()<=13.2&&l.longitude()>=80&&l.longitude()<=80.32;
    }
    public static boolean peak(LocalDateTime t){
        int h=t.getHour();
        return h>=8&&h<11||h>=17&&h<21;
    }
    public static boolean hotspot(Location l){
        return l.isWithinKm(CHENNAI_CENTRAL,1.5)||l.isWithinKm(KOYAMBEDU,1.5)||l.isWithinKm(CHENNAI_AIRPORT,1.5);
    }
    public static boolean congested(Location l){
        return l.isWithinKm(T_NAGAR,3)||l.isWithinKm(KOYAMBEDU,3)||l.isWithinKm(PERUNGUDI,3)||l.isWithinKm(SHOLINGANALLUR,3);
    }
}
