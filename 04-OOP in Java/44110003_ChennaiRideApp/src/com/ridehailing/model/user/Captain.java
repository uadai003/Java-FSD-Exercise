package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.vehicle.*;
public final class Captain extends User {
    private static int counter=2000;
    private final Vehicle vehicle;
    private final double preferred;
    private CaptainStatus status=CaptainStatus.KYC_PENDING;
    private Money dues;
    private LocalDateTime freeSince;
    private int offers,accepted;
    public Captain(String n,String p,Location l,Vehicle v){
        this(n,p,l,v,60);
    }
    public Captain(String n,String p,Location l,Vehicle v,double k){
        this(n,p,l,v,k,0,5,Money.ZERO);
    }
    public Captain(String n,String p,Location l,Vehicle v,double k,int count,int stars,Money d){
        super("CAP-"+(++counter),n,p,l);
        vehicle=Objects.requireNonNull(v);
        preferred=k;
        dues=d;
        for(int i=0;i<count;i++)receiveRating(stars);
    }
    public String getRole(){
        return "Captain";
    }
    public Vehicle getVehicle(){
        return vehicle;
    }
    public CaptainStatus getStatus(){
        return status;
    }
    public Money getDuesOwed(){
        return dues;
    }
    public void addDues(Money m){
        dues=dues.plus(m);
    }
    public void settleDues(){
        dues=Money.ZERO;
    }
    public boolean flagged(){
        return getRatingCount()>=5&&getAverageRating()<4;
    }
    public double acceptanceRate(){
        return offers==0?0:100.0*accepted/offers;
    }
    public boolean offer(double km){
        offers++;
        return km<=preferred;
    }
    public LocalDateTime freeSince(){
        return freeSince;
    }
    public void verifyKyc(){
        if(status!=CaptainStatus.KYC_PENDING)throw new IllegalStateException();
        status=CaptainStatus.OFFLINE;
    }
    public void goOnline(Location l,LocalDateTime t)throws CaptainNotEligibleException{
        if(status!=CaptainStatus.OFFLINE)throw new CaptainNotEligibleException("Not offline");
        moveTo(l);
        freeSince=t;
        status=CaptainStatus.AVAILABLE;
    }
    public void goOffline()throws CaptainBusyException{
        if(status==CaptainStatus.ON_RIDE)throw new CaptainBusyException("Busy");
        if(status==CaptainStatus.KYC_PENDING)throw new IllegalStateException();
        status=CaptainStatus.OFFLINE;
    }
    public void acceptRide(String id,LocalDateTime t)throws CaptainBusyException{
        if(!status.canReceiveOffers())throw new CaptainBusyException("Busy");
        accepted++;
        status=CaptainStatus.ON_RIDE;
    }
    public void reachPickup(Location l){
        if(status!=CaptainStatus.ON_RIDE)throw new IllegalStateException();
        moveTo(l);
    }
    public void finishRide(Location l,LocalDateTime t){
        reachPickup(l);
        freeSince=t;
        status=CaptainStatus.AVAILABLE;
    }
}
