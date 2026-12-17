package com.ridehailing.model.payment;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
public final class CashPayment implements Payable {
    private PaymentStatus status=PaymentStatus.NOT_ATTEMPTED;
    private String message="Not attempted";
    public PaymentStatus pay(Money amount){
        if(status!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Already attempted");
        status=PaymentStatus.SUCCESS;
        message="Cash collected";
        return status;
    }
    public PaymentMethod method(){
        return PaymentMethod.CASH;
    }
    public PaymentStatus status(){
        return status;
    }
    public String resultMessage(){
        return message;
    }
}
