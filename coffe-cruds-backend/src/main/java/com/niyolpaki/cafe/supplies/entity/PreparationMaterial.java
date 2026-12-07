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

@Entity
@Table(name = "preparation_materials")
@Getter
@Setter
@NoArgsConstructor
public class PreparationMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, length = 16)
    private String purchaseUnit;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal purchaseAmount;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal purchasePrice;

    @Column(nullable = false, precision = 16, scale = 6)
    private BigDecimal usageCost;

    @Column(nullable = false, length = 16)
    private String usageUnit;
}
