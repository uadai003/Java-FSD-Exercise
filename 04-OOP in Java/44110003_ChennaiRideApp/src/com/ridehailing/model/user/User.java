package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public abstract class User {
    private final String id,name,phone;
    private Location location;
    private int count,total;
    protected User(String i,String n,String p,Location l){
        if(n.isBlank()||!p.matches("\\+91 \\d{5} \\d{5}")||l==null)throw new IllegalArgumentException();
        id=i;
        name=n;
        phone=p;
        location=l;
    }
    public String getId(){
        return id;
    }
    public Location getLocation(){
        return location;
    }
    protected final void moveTo(Location l){
        location=Objects.requireNonNull(l);
    }
    public abstract String getRole();
    public void receiveRating(int s){
        if(s<1||s>5)throw new IllegalArgumentException();
        count++;
        total+=s;
    }
    public int getRatingCount(){
        return count;
    }
    public double getAverageRating(){
        return count==0?0:(double)total/count;
    }
    public final boolean equals(Object o){
        return o instanceof User u&&id.equals(u.id);
    }
    public final int hashCode(){
        return id.hashCode();
    }
    public String toString(){
        return id+" "+name;
    }
}
