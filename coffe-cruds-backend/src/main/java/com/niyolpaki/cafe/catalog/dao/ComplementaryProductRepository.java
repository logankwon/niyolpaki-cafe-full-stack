package com.niyolpaki.cafe.catalog.dao;

import com.niyolpaki.cafe.catalog.entity.ComplementaryProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplementaryProductRepository extends JpaRepository<ComplementaryProduct, Long> {
    List<ComplementaryProduct> findByAvailableTrueOrderByCategoryAscNameAsc();
}
