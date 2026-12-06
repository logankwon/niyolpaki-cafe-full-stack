package com.niyolpaki.cafe.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 140)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryCategory category;

    @Column(nullable = false, length = 16)
    private String unit;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityOnHand;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal reorderPoint;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal unitCost;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private Long version;
}
