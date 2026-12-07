package com.niyolpaki.cafe.supplies.dao;

import com.niyolpaki.cafe.supplies.entity.PreparationMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreparationMaterialRepository extends JpaRepository<PreparationMaterial, Long> {

    List<PreparationMaterial> findAllByOrderByCategoryAscNameAsc();

    Optional<PreparationMaterial> findByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
