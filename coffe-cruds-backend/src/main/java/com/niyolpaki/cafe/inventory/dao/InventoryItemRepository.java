package com.niyolpaki.cafe.inventory.dao;

import com.niyolpaki.cafe.inventory.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findAllByOrderByCategoryAscNameAsc();

    Optional<InventoryItem> findBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}
