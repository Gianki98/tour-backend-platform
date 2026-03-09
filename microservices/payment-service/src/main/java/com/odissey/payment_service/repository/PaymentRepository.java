package com.odissey.payment_service.repository;

import com.odissey.payment_service.dto.request.PaymentTotalsResponse;
import com.odissey.payment_service.entity.Payment;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<@NonNull Payment, @NonNull String> {

    boolean existsByBookingCodeAndCustomerId(String bookingCode, int customerId);

    @Modifying @Transactional
    @Query("UPDATE Payment p SET " +
            "p.refund = -1f, " +
            "p.updatedAt = :now, " +
            "p.updatedBy = :serviceUser " +
            "WHERE p.bookingCode IN(:bookingCodes)")
    void cancelPaymentsByBookingCodes(List<String> bookingCodes, LocalDateTime now, int serviceUser);

    @Query(value = "WITH totals AS (" +
            "    SELECT " +
            "        SUM(CASE WHEN p.refund > 0 THEN p.amount ELSE 0 END) AS totalGain, " +
            "        SUM(CASE WHEN p.refund < 0 THEN p.amount * p.refund ELSE 0 END) AS totalRefund, " +
            "        p.currency " +
            "    FROM payments p " +
            "    WHERE (p.created_at BETWEEN :start AND :end) " +
            "      AND (:bookingCodes IS NULL OR p.booking_code IN(:bookingCodes)) " +
            "    GROUP BY p.currency" +
            ") " +
            "SELECT totalGain, totalRefund, currency FROM totals", nativeQuery = true)
    List<PaymentTotalsResponse> getTotals(List<String> bookingCodes, LocalDate start, LocalDate end);

}
