package com.igirepay.idempotency_gateway.controller;

import com.igirepay.idempotency_gateway.model.PaymentRequest;
import com.igirepay.idempotency_gateway.model.PaymentResponse;
import com.igirepay.idempotency_gateway.storage.IdempotencyRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class PaymentController {

    private final Map<String, IdempotencyRecord> storage = new ConcurrentHashMap<>();

    @PostMapping("/process-payment")
    public ResponseEntity<?> processPayment(
            @RequestBody PaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) throws InterruptedException {

        synchronized (idempotencyKey.intern()) {

            if (storage.containsKey(idempotencyKey)) {

                IdempotencyRecord existingRecord = storage.get(idempotencyKey);

                boolean sameRequest =
                        existingRecord.getRequest().getAmount() == request.getAmount()
                                &&
                                existingRecord.getRequest().getCurrency().equals(request.getCurrency());

                if (!sameRequest) {
                    return ResponseEntity.status(409)
                            .body(Map.of(
                                    "error",
                                    "Idempotency key already used for a different request body."
                            ));
                }

                return ResponseEntity.ok()
                        .header("X-Cache-Hit", "true")
                        .body(existingRecord.getResponse());
            }

            Thread.sleep(2000);

            PaymentResponse response =
                    new PaymentResponse(
                            "Charged "
                                    + request.getAmount()
                                    + " "
                                    + request.getCurrency()
                    );

            storage.put(
                    idempotencyKey,
                    new IdempotencyRecord(request, response)
            );

            return ResponseEntity.ok(response);
        }
    }
}