package com.smartretail.repository;

import com.smartretail.model.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    /** User-safe lookup used by returns. */
    @Query("SELECT si FROM SaleItem si JOIN si.sale s " +
           "WHERE si.id = :id AND s.userId = :userId")
    Optional<SaleItem> findByIdAndSaleUserId(@Param("id") Integer id,
                                             @Param("userId") Integer userId);

    @Query("SELECT p.name, SUM(si.quantity), SUM(si.lineTotal) " +
           "FROM SaleItem si JOIN si.product p JOIN si.sale s " +
           "WHERE s.userId = :userId AND s.saleDate BETWEEN :start AND :end " +
           "GROUP BY p.id, p.name " +
           "ORDER BY SUM(si.quantity) DESC")
    List<Object[]> findProductSalesBetween(@Param("userId") Integer userId,
                                           @Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end);

    @Query("SELECT YEAR(s.saleDate), MONTH(s.saleDate), p.id, p.name, SUM(si.quantity) " +
           "FROM SaleItem si JOIN si.product p JOIN si.sale s " +
           "WHERE s.userId = :userId " +
           "GROUP BY YEAR(s.saleDate), MONTH(s.saleDate), p.id, p.name " +
           "ORDER BY p.id, YEAR(s.saleDate), MONTH(s.saleDate)")
    List<Object[]> findMonthlyProductSales(@Param("userId") Integer userId);
}
