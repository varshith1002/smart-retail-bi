package com.smartretail.repository;

import com.smartretail.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findAllByUserId(Integer userId);

    Optional<Product> findByIdAndUserId(Integer id, Integer userId);

    List<Product> findByUserIdAndNameContainingIgnoreCase(Integer userId, String name);

    List<Product> findByUserIdAndCategoryIgnoreCase(Integer userId, String category);

    List<Product> findByUserIdAndNameContainingIgnoreCaseAndCategoryIgnoreCase(
            Integer userId, String name, String category);
}
