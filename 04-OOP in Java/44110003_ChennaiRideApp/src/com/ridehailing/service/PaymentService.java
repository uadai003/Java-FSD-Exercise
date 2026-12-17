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
public final class PaymentService {
    private final EarningsService earnings;
    private final Random random;
    public PaymentService(EarningsService e,Random r){
        earnings=e;
        random=r;
    }
    public void pay(Ride r,PaymentMethod m,LocalDateTime t)throws RideHailingException{
        if(r.getStatus()!=RideStatus.IN_PROGRESS&&r.getStatus()!=RideStatus.PAYMENT_PENDING||r.receipt()==null)throw new InvalidRideStatusException("Cannot pay");
        Customer c=r.request().customer();
        Payable payable=switch(m){
            case CASH->new CashPayment();
            case WALLET->new WalletPayment(c);
            case UPI->new UpiPayment(c.getUpiId().endsWith("@outage")&&t.getHour()>=12&&t.getHour()<23,random);
        }
        ;
        try{
            PaymentStatus s=payable.pay(r.receipt().total());
            System.out.println(payable.resultMessage());
            if(s==PaymentStatus.FAILED){
                r.markPaymentPending(t);
                return;
            }
        }
        catch(InsufficientWalletBalanceException e){
            r.markPaymentPending(t);
            System.out.println(e.getMessage());
            return;
        }
        r.complete(m,t);
        earnings.record(r,m);
        c.clearFees();
        if(!r.receipt().coupon().isZero())c.use(r.request().coupon());
    }
}
