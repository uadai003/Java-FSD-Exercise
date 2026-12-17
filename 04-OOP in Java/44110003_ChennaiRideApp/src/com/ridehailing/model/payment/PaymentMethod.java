package com.ridehailing.model.payment;
public enum PaymentMethod {
    UPI(true),CASH(false),WALLET(true);
    private final boolean digital;
    PaymentMethod(boolean d){
        digital=d;
    }
    public boolean digital(){
        return digital;
    }
}
