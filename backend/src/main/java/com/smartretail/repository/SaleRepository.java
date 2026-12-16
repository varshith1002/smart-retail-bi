package com.smartretail.repository;

import com.smartretail.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

    List<Sale> findByUserId(Integer userId);

    List<Sale> findByUserIdAndSaleDateBetween(Integer userId, LocalDateTime start, LocalDateTime end);

    List<Sale> findTop5ByUserIdOrderBySaleDateDesc(Integer userId);

    @Query("SELECT YEAR(s.saleDate), MONTH(s.saleDate), SUM(s.totalAmount) " +
           "FROM Sale s " +
           "WHERE s.userId = :userId AND s.saleDate BETWEEN :start AND :end " +
           "GROUP BY YEAR(s.saleDate), MONTH(s.saleDate) " +
           "ORDER BY YEAR(s.saleDate), MONTH(s.saleDate)")
    List<Object[]> findMonthlyRevenueByUserId(@Param("userId") Integer userId,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);
}
