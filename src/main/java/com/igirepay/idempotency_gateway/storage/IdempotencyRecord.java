package com.igirepay.idempotency_gateway.storage;

import com.igirepay.idempotency_gateway.model.PaymentRequest;
import com.igirepay.idempotency_gateway.model.PaymentResponse;

public class IdempotencyRecord {

    private PaymentRequest request;
    private PaymentResponse response;

    public IdempotencyRecord(PaymentRequest request, PaymentResponse response) {
        this.request = request;
        this.response = response;
    }

    public PaymentRequest getRequest() {
        return request;
    }

    public PaymentResponse getResponse() {
        return response;
    }
}