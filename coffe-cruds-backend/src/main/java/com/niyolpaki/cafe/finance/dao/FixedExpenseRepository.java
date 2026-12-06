package com.niyolpaki.cafe.finance.dao;

import com.niyolpaki.cafe.finance.entity.FixedExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FixedExpenseRepository extends JpaRepository<FixedExpense, Long> {

    List<FixedExpense> findByActiveTrueAndIncurredOnGreaterThanEqualAndIncurredOnLessThanEqualOrderByIncurredOnDesc(
            LocalDate from,
            LocalDate to
    );

    @Query("""
            select coalesce(sum(e.amount), 0)
            from FixedExpense e
            where e.active = true
              and e.incurredOn >= :from
              and e.incurredOn <= :to
            """)
    BigDecimal sumActiveBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
