package com.ridehailing.model.payment;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
public final class UpiPayment implements Payable {
    private PaymentStatus status=PaymentStatus.NOT_ATTEMPTED;
    private String message="Not attempted";
    private final boolean outage;
    private final Random random;
    public UpiPayment(boolean o,Random r){
        outage=o;
        random=r;
    }
    public PaymentStatus pay(Money amount){
        if(status!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Already attempted");
        status=outage?PaymentStatus.FAILED:PaymentStatus.SUCCESS;
        message=outage?"Bank outage":"UPI reference "+(100000000000L+random.nextLong(900000000000L));
        return status;
    }
    public PaymentMethod method(){
        return PaymentMethod.UPI;
    }
    public PaymentStatus status(){
        return status;
    }
    public String resultMessage(){
        return message;
    }
}
