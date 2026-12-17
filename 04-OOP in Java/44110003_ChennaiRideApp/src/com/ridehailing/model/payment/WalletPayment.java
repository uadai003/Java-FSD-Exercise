package com.ridehailing.model.payment;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
public final class WalletPayment implements Payable {
    private PaymentStatus status=PaymentStatus.NOT_ATTEMPTED;
    private String message="Not attempted";
    private final Customer customer;
    public WalletPayment(Customer c){
        customer=c;
    }
    public PaymentStatus pay(Money amount)throws InsufficientWalletBalanceException{
        if(status!=PaymentStatus.NOT_ATTEMPTED)throw new IllegalStateException("Already attempted");
        try{
            customer.debitWallet(amount);
            status=PaymentStatus.SUCCESS;
            message="Wallet debited";
        }
        catch(InsufficientWalletBalanceException e){
            status=PaymentStatus.FAILED;
            message=e.getMessage();
            throw e;
        }
        return status;
    }
    public PaymentMethod method(){
        return PaymentMethod.WALLET;
    }
    public PaymentStatus status(){
        return status;
    }
    public String resultMessage(){
        return message;
    }
}
