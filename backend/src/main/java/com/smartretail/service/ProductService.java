package com.smartretail.service;

import com.smartretail.dto.ProductDTO;
import com.smartretail.model.Product;
import com.smartretail.repository.ProductRepository;
import com.smartretail.util.UnitConverter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final BigDecimal LOW_STOCK_THRESHOLD = BigDecimal.valueOf(5);

    private final ProductRepository productRepository;
    private final UnitConverter unitConverter = new UnitConverter();

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> getProducts(Integer userId, String name, String category, String stockStatus) {
        List<Product> products;

        boolean hasName = name != null && !name.trim().isEmpty();
        boolean hasCategory = category != null && !category.trim().isEmpty();

        if (hasName && hasCategory) {
            products = productRepository.findByUserIdAndNameContainingIgnoreCaseAndCategoryIgnoreCase(
                    userId, name.trim(), category.trim());
        } else if (hasName) {
            products = productRepository.findByUserIdAndNameContainingIgnoreCase(userId, name.trim());
        } else if (hasCategory) {
            products = productRepository.findByUserIdAndCategoryIgnoreCase(userId, category.trim());
        } else {
            products = productRepository.findAllByUserId(userId);
        }

        if (stockStatus != null && !stockStatus.trim().isEmpty()) {
            String wanted = stockStatus.trim();
            products = products.stream()
                    .filter(p -> getStockStatus(p.getStockQuantity()).equalsIgnoreCase(wanted))
                    .collect(Collectors.toList());
        }

        return products.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ProductDTO getById(Integer userId, Integer id) {
        Product product = productRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        return toDTO(product);
    }

    public ProductDTO create(Integer userId, ProductDTO dto) {
        validate(dto);
        Product product = new Product();
        product.setUserId(userId);
        apply(dto, product);
        return toDTO(productRepository.save(product));
    }

    public ProductDTO update(Integer userId, Integer id, ProductDTO dto) {
        validate(dto);
        Product product = productRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        apply(dto, product);
        return toDTO(productRepository.save(product));
    }

    public void delete(Integer userId, Integer id) {
        Product product = productRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        productRepository.delete(product);
    }

    private void validate(ProductDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (dto.getCategory() == null || dto.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        // Old clients that do not send a unit keep working as piece-based products.
        if (dto.getUnitType() == null || dto.getUnitType().trim().isEmpty()) {
            dto.setUnitType(UnitConverter.UNIT);
        } else {
            dto.setUnitType(unitConverter.normalizeBaseUnit(dto.getUnitType()));
        }
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be 0 or more.");
        }
        if (dto.getStockQuantity() == null || dto.getStockQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stock quantity must be 0 or more.");
        }
    }

    private void apply(ProductDTO dto, Product product) {
        product.setName(dto.getName().trim());
        product.setCategory(dto.getCategory().trim());
        product.setUnitType(dto.getUnitType());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity().setScale(3, java.math.RoundingMode.HALF_UP));
    }

    private String getStockStatus(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) return "Out of Stock";
        if (qty.compareTo(LOW_STOCK_THRESHOLD) <= 0) return "Low Stock";
        return "In Stock";
    }

    private ProductDTO toDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setUnitType(product.getUnitType() == null ? UnitConverter.UNIT : product.getUnitType());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setStockStatus(getStockStatus(product.getStockQuantity()));
        return dto;
    }
}
