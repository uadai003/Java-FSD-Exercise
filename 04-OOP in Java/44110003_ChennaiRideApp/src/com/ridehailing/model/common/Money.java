package com.ridehailing.model.common;
import java.math.*;
import java.text.*;
import java.util.*;
public final class Money {
    private final BigDecimal value;
    private Money(BigDecimal v){
        if(v.signum()<0)throw new IllegalArgumentException("Negative money");
        value=v.setScale(2,RoundingMode.HALF_UP);
    }
    public static final Money ZERO=of(0);
    public static Money of(long v){
        return of(BigDecimal.valueOf(v));
    }
    public static Money of(String v){
        return of(new BigDecimal(v));
    }
    public static Money of(BigDecimal v){
        return new Money(v);
    }
    public Money plus(Money m){
        return of(value.add(m.value));
    }
    public Money minus(Money m){
        return of(value.subtract(m.value));
    }
    public Money times(double n){
        return of(value.multiply(BigDecimal.valueOf(n)));
    }
    public Money percent(int n){
        return of(value.multiply(BigDecimal.valueOf(n)).movePointLeft(2));
    }
    public boolean isGreaterThan(Money m){
        return value.compareTo(m.value)>0;
    }
    public boolean isLessThan(Money m){
        return m.isGreaterThan(this);
    }
    public Money max(Money m){
        return isGreaterThan(m)?this:m;
    }
    public Money min(Money m){
        return isLessThan(m)?this:m;
    }
    public boolean isZero(){
        return equals(ZERO);
    }
    public boolean equals(Object o){
        return o instanceof Money m && value.equals(m.value);
    }
    public int hashCode(){
        return value.hashCode();
    }
    public String toString(){
        return "₹"+new DecimalFormat("#,##0.00",DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }
}
