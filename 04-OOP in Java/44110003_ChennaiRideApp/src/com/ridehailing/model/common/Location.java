package com.ridehailing.model.common;
public final class Location {
    private final String name;
    private final double latitude,longitude;
    public Location(String n,double a,double b){
        name=java.util.Objects.requireNonNull(n);
        latitude=a;
        longitude=b;
    }
    public double latitude(){
        return latitude;
    }
    public double longitude(){
        return longitude;
    }
    public double distanceTo(Location o){
        double a=Math.pow(Math.sin(Math.toRadians(o.latitude-latitude)/2),2)+Math.cos(Math.toRadians(latitude))*Math.cos(Math.toRadians(o.latitude))*Math.pow(Math.sin(Math.toRadians(o.longitude-longitude)/2),2);
        return 6371*2*Math.asin(Math.sqrt(Math.min(1,a)));
    }
    public boolean isWithinKm(Location o,double k){
        return distanceTo(o)<=k;
    }
    public boolean isWithinMeters(Location o,double m){
        return isWithinKm(o,m/1000);
    }
    public Location pointTowards(Location o,double f,String n){
        if(f<0||f>1)throw new IllegalArgumentException();
        return new Location(n,latitude+(o.latitude-latitude)*f,longitude+(o.longitude-longitude)*f);
    }
    public boolean equals(Object o){
        return o instanceof Location l&&Double.compare(latitude,l.latitude)==0&&Double.compare(longitude,l.longitude)==0;
    }
    public int hashCode(){
        return java.util.Objects.hash(latitude,longitude);
    }
    public String toString(){
        return name;
    }
}
