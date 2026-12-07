package com.niyolpaki.cafe.supplies.dao;

import com.niyolpaki.cafe.supplies.entity.SupplyPurchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplyPurchaseRepository extends JpaRepository<SupplyPurchase, Long> {

    List<SupplyPurchase> findAllByOrderByPurchasedOnDescIdDesc();
}
