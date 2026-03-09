package com.odissey.payment_service.exception;

public class PaymentException extends RuntimeException {

    public PaymentException(String message) {
        super(message);
    }

    public String message(){
        return getMessage();
    }
}
