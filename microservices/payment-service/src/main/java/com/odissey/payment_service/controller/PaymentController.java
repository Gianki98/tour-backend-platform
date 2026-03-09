package com.odissey.payment_service.controller;

import com.odissey.payment_service.dto.request.PaymentTotalsResponse;
import com.odissey.payment_service.service.PaymentService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{bookingCode}/{paymentType}")
    public ResponseEntity<@NonNull String> create(
            @PathVariable @NotBlank String bookingCode,
            @PathVariable @NotBlank String paymentType,
            @RequestHeader("X-User-Id") int createdBy){
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(bookingCode, paymentType, createdBy));
    }

    @PatchMapping("/refund")
    public ResponseEntity<@NonNull Void> cancelPaymentsByBookingCodes(@RequestBody List<String> bookingCodes){
        paymentService.cancelPaymentsByBookingCodes(bookingCodes);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping
    public ResponseEntity<@NonNull List<PaymentTotalsResponse>> getTotals(
            @RequestParam(required = false) @Positive Integer tourId,
            @RequestParam(required = false) LocalDate start,
            @RequestParam(defaultValue = "9999-12-31") LocalDate end
    ){
        return ResponseEntity.status(HttpStatus.OK).body(paymentService.getTotals(tourId, start, end));
    }
}
