package com.anoxi.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String orderNumber;
    @Column(nullable = false)
    private String status; // SUCCESS/FAILED
    @Column(nullable = false)
    private long amountCents;
    private String failureReason;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
