package com.odissey.payment_service.dto.request;

public interface PaymentTotalsResponse {
    float getTotalGain();
    float getTotalRefund();
    String getCurrency();
}
