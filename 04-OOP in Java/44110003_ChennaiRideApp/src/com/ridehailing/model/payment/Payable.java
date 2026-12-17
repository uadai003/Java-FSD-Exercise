package com.ridehailing.model.payment;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
public interface Payable {
    PaymentStatus pay(Money amount)throws RideHailingException;
    PaymentMethod method();
    PaymentStatus status();
    String resultMessage();
}
