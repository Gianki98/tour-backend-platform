package com.odissey.payment_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.DialectOverride;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
@Table(name = "payments", uniqueConstraints = {@UniqueConstraint(columnNames = {"customer_id", "booking_code"})})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Check(constraints = "amount > 0")
public class Payment {

    @Id
    private String id; // "timestamp-userId"

    @Column(nullable = false)
    private int customerId; // colui che paga

    @Column(nullable = false)
    private String bookingCode;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private float amount;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType paymentType;

    private float refund; // di default: 1.0; se -1.0 -> rimborsato per cancellazione o disdetta del tour

    @Column(nullable = false, updatable = false)
    private int createdBy;

    private Integer updatedBy;

    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
    }

    public Payment(String id, int customerId, String bookingCode, float amount, String currency, PaymentType paymentType, int createdBy) {
        this.id = id;
        this.customerId = customerId;
        this.bookingCode = bookingCode;
        this.amount = amount;
        this.currency = currency;
        this.paymentType = paymentType;
        this.createdBy = createdBy;
        this.refund = 1.0f;
    }
}
