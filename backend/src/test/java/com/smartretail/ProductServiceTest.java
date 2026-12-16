package com.smartretail;

import com.smartretail.dto.ProductDTO;
import com.smartretail.model.Product;
import com.smartretail.repository.ProductRepository;
import com.smartretail.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProductBelongsToLoggedInUser() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productService.create(7, productDTO("Rice", "Grocery", "50", "20", "KG"));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertEquals(7, captor.getValue().getUserId());
        assertEquals("Rice", captor.getValue().getName());
        assertEquals("KG", captor.getValue().getUnitType());
    }

    @Test
    void createProductDefaultsOldClientsToUnit() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        productService.create(7, productDTO("T-Shirt", "Clothing", "299", "12", null));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertEquals("UNIT", captor.getValue().getUnitType());
    }

    @Test
    void getProductsUsesUserScopedQuery() {
        Product product = product("Mouse", "Electronics", new BigDecimal("499"), "8.500", "UNIT");
        when(productRepository.findAllByUserId(7)).thenReturn(List.of(product));

        List<ProductDTO> result = productService.getProducts(7, null, null, null);

        assertEquals(1, result.size());
        assertEquals("Mouse", result.get(0).getName());
        assertEquals(0, new BigDecimal("8.500").compareTo(result.get(0).getStockQuantity()));
        verify(productRepository).findAllByUserId(7);
        verify(productRepository, never()).findAll();
    }

    @Test
    void getProductsFiltersByCategoryForUser() {
        when(productRepository.findByUserIdAndCategoryIgnoreCase(7, "Clothing"))
                .thenReturn(List.of(product("Jeans", "Clothing", new BigDecimal("999"), "4", "UNIT")));

        List<ProductDTO> result = productService.getProducts(7, null, "Clothing", null);

        assertEquals(1, result.size());
        assertEquals("Low Stock", result.get(0).getStockStatus());
        verify(productRepository).findByUserIdAndCategoryIgnoreCase(7, "Clothing");
    }

    @Test
    void getByIdRejectsProductFromAnotherUser() {
        when(productRepository.findByIdAndUserId(3, 7)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productService.getById(7, 3));
    }

    @Test
    void rejectsUnsupportedUnitType() {
        ProductDTO dto = productDTO("Rice", "Grocery", "50", "20", "DOZEN");

        assertThrows(IllegalArgumentException.class, () -> productService.create(7, dto));
    }

    private ProductDTO productDTO(String name, String category, String price, String stock, String unit) {
        ProductDTO dto = new ProductDTO();
        dto.setName(name);
        dto.setCategory(category);
        dto.setUnitType(unit);
        dto.setPrice(new BigDecimal(price));
        dto.setStockQuantity(new BigDecimal(stock));
        return dto;
    }

    private Product product(String name, String category, BigDecimal price, String stock, String unit) {
        Product product = new Product();
        product.setId(1);
        product.setUserId(7);
        product.setName(name);
        product.setCategory(category);
        product.setUnitType(unit);
        product.setPrice(price);
        product.setStockQuantity(new BigDecimal(stock));
        return product;
    }
}
