package com.anoxi.entities;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Table(name = "products", indexes = @Index(name = "ux_products_sku", columnList = "sku", unique = true))
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private long priceCents;
    @Column(nullable = false)
    private int stock;

    @Version
    private long version; // optimistic locking
}
