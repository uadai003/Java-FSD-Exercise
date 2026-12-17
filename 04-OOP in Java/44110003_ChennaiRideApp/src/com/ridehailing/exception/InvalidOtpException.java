package com.ridehailing.exception;
public class InvalidOtpException extends RideHailingException {
    private final int attemptsLeft;
    public InvalidOtpException(int n){
        super("Wrong OTP; attempts left: "+n);
        attemptsLeft=n;
    }
    public int getAttemptsLeft(){
        return attemptsLeft;
    }
}
