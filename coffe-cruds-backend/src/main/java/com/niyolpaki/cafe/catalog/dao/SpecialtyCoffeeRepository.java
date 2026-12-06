package com.niyolpaki.cafe.catalog.dao;

import com.niyolpaki.cafe.catalog.entity.SpecialtyCoffee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialtyCoffeeRepository extends JpaRepository<SpecialtyCoffee, Long> {
    List<SpecialtyCoffee> findByAvailableTrueOrderByCategoryAscNameAsc();
}
