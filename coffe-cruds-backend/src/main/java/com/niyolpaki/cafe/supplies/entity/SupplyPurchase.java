package com.niyolpaki.cafe.supplies.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "supply_purchases")
@Getter
@Setter
@NoArgsConstructor
public class SupplyPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal packQuantity;

    @Column(nullable = false, length = 400)
    private String description;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal unitCost;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate purchasedOn;

    @Column(nullable = false, length = 80)
    private String storeName;

    @Column(length = 40)
    private String discountNote;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal finalCost;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal realPrice;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal pieces;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal pieceCost;
}
