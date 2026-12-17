package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.ride.*;
public final class Customer extends User {
    private static int counter=1000;
    private final String upiId;
    private Money wallet=Money.ZERO;
    private final List<Ride> history=new ArrayList<>();
    private final List<OutstandingFee> fees=new ArrayList<>();
    private final Set<String> coupons=new HashSet<>();
    public Customer(String n,String p,Location l,String u){
        super("CUS-"+(++counter),n,p,l);
        if(!u.contains("@"))throw new IllegalArgumentException();
        upiId=u;
    }
    public String getRole(){
        return "Customer";
    }
    public String getUpiId(){
        return upiId;
    }
    public Money getWalletBalance(){
        return wallet;
    }
    public void topUpWallet(Money m){
        if(m.isZero()||m.isGreaterThan(Money.of(10000)))throw new IllegalArgumentException();
        wallet=wallet.plus(m);
    }
    public void debitWallet(Money m)throws InsufficientWalletBalanceException{
        if(wallet.isLessThan(m))throw new InsufficientWalletBalanceException(wallet,m);
        wallet=wallet.minus(m);
    }
    public List<Ride> getRideHistory(){
        return List.copyOf(history);
    }
    public void addRide(Ride r){
        history.add(r);
    }
    public void arrive(Location l){
        moveTo(l);
    }
    public List<OutstandingFee> fees(){
        return List.copyOf(fees);
    }
    public void addFee(OutstandingFee f){
        fees.add(f);
    }
    public void clearFees(){
        fees.clear();
    }
    public boolean used(String c){
        return coupons.contains(c);
    }
    public void use(String c){
        coupons.add(c);
    }
}
