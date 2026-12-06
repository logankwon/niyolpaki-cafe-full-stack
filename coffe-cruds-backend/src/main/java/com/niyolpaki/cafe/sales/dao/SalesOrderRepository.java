package com.niyolpaki.cafe.sales.dao;

import com.niyolpaki.cafe.sales.entity.OrderStatus;
import com.niyolpaki.cafe.sales.entity.SalesOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    long countByCreatedAtGreaterThanEqual(Instant from);

    @EntityGraph(attributePaths = "lines")
    List<SalesOrder> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
            Instant from,
            Instant to
    );

    @Query("""
            select o from SalesOrder o
            where o.status = :status
              and o.createdAt >= :from
              and o.createdAt < :to
            """)
    List<SalesOrder> findByStatusAndPeriod(
            @Param("status") OrderStatus status,
            @Param("from") Instant from,
            @Param("to") Instant to
    );
}
