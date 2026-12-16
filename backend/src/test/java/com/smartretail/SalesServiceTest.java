package com.smartretail;

import com.smartretail.dto.ReturnRequestDTO;
import com.smartretail.dto.SaleRequestDTO;
import com.smartretail.dto.SaleResponseDTO;
import com.smartretail.model.Product;
import com.smartretail.model.Sale;
import com.smartretail.model.SaleItem;
import com.smartretail.repository.ProductRepository;
import com.smartretail.repository.SaleItemRepository;
import com.smartretail.repository.SaleRepository;
import com.smartretail.service.SalesService;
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
class SalesServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleItemRepository saleItemRepository;

    @InjectMocks
    private SalesService salesService;

    @Test
    void createSaleCalculatesTotalAndReducesStock() {
        Product product = product(3, "T-Shirt", "199.50", "10", "UNIT");
        when(productRepository.findByIdAndUserId(3, 7)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            sale.setId(1);
            return sale;
        });

        SaleResponseDTO response = salesService.createSale(7, request(3, "2", "UNIT"));

        assertEquals(0, new BigDecimal("399.00").compareTo(response.getTotalAmount()));
        assertEquals(0, new BigDecimal("8.000").compareTo(product.getStockQuantity()));
        assertEquals(1, response.getItems().size());
        assertEquals("T-Shirt", response.getItems().get(0).getProductName());
        assertEquals(0, new BigDecimal("2.000").compareTo(response.getItems().get(0).getDisplayQuantity()));
        verify(productRepository).save(product);
    }

    @Test
    void createSaleConvertsGramsAndUsesBasePrice() {
        Product rice = product(3, "Rice", "50", "20", "KG");
        when(productRepository.findByIdAndUserId(3, 7)).thenReturn(Optional.of(rice));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            sale.setId(2);
            return sale;
        });

        SaleResponseDTO response = salesService.createSale(7, request(3, "750", "G"));

        assertEquals(0, new BigDecimal("37.50").compareTo(response.getTotalAmount()));
        assertEquals(0, new BigDecimal("19.250").compareTo(rice.getStockQuantity()));
        SaleResponseDTO.SaleLineDTO line = response.getItems().get(0);
        assertEquals(0, new BigDecimal("0.750").compareTo(line.getQuantity()));
        assertEquals(0, new BigDecimal("750").compareTo(line.getDisplayQuantity()));
        assertEquals("G", line.getDisplayUnit());
    }

    @Test
    void createSaleRejectsInsufficientStock() {
        Product product = product(3, "T-Shirt", "199.50", "1", "UNIT");
        when(productRepository.findByIdAndUserId(3, 7)).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class, () -> salesService.createSale(7, request(3, "2", "UNIT")));
        assertEquals(0, new BigDecimal("1").compareTo(product.getStockQuantity()));
        verify(saleRepository, never()).save(any(Sale.class));
    }

    @Test
    void createSaleRejectsProductFromAnotherUser() {
        when(productRepository.findByIdAndUserId(3, 7)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> salesService.createSale(7, request(3, "1", "UNIT")));
    }

    @Test
    void createSaleRejectsEmptyCart() {
        SaleRequestDTO request = new SaleRequestDTO();
        request.setItems(List.of());

        assertThrows(IllegalArgumentException.class, () -> salesService.createSale(7, request));
    }

    @Test
    void returnRestocksSpecificBillItemAndKeepsOriginalTotal() {
        Product oil = product(5, "Oil", "120", "10", "LITRE");
        when(productRepository.findByIdAndUserId(5, 7)).thenReturn(Optional.of(oil));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            sale.setId(3);
            return sale;
        });

        salesService.createSale(7, request(5, "500", "ML"));

        ArgumentCaptor<Sale> saleCaptor = ArgumentCaptor.forClass(Sale.class);
        verify(saleRepository).save(saleCaptor.capture());
        SaleItem item = saleCaptor.getValue().getItems().get(0);
        item.setId(12);

        when(saleItemRepository.findByIdAndSaleUserId(12, 7)).thenReturn(Optional.of(item));
        when(saleItemRepository.save(any(SaleItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReturnRequestDTO returnRequest = new ReturnRequestDTO();
        returnRequest.setSaleItemId(12);
        returnRequest.setQuantity(new BigDecimal("250"));
        SaleResponseDTO updated = salesService.returnItem(7, returnRequest);

        assertEquals(0, new BigDecimal("9.750").compareTo(oil.getStockQuantity()));
        assertEquals(0, new BigDecimal("60.00").compareTo(updated.getTotalAmount()));
        assertEquals(0, new BigDecimal("30.00").compareTo(updated.getReturnedAmount()));
        assertEquals(0, new BigDecimal("30.00").compareTo(updated.getNetTotal()));
        SaleResponseDTO.SaleLineDTO line = updated.getItems().get(0);
        assertEquals(0, new BigDecimal("250").compareTo(line.getReturnedDisplayQuantity()));
        assertEquals(0, new BigDecimal("250").compareTo(line.getNetDisplayQuantity()));
    }

    @Test
    void returnRejectsMoreThanRemainingBillQuantity() {
        Product rice = product(3, "Rice", "50", "10", "KG");
        Sale sale = new Sale();
        sale.setId(4);
        sale.setUserId(7);
        sale.setTotalAmount(new BigDecimal("50.00"));

        SaleItem item = new SaleItem();
        item.setId(15);
        item.setSale(sale);
        item.setProduct(rice);
        item.setQuantity(new BigDecimal("1.000"));
        item.setDisplayQuantity(new BigDecimal("1000"));
        item.setDisplayUnit("G");
        item.setUnitPrice(new BigDecimal("50"));
        item.setLineTotal(new BigDecimal("50.00"));
        item.setReturnedQuantity(BigDecimal.ZERO);
        sale.setItems(List.of(item));

        when(saleItemRepository.findByIdAndSaleUserId(15, 7)).thenReturn(Optional.of(item));

        ReturnRequestDTO returnRequest = new ReturnRequestDTO();
        returnRequest.setSaleItemId(15);
        returnRequest.setQuantity(new BigDecimal("1500"));

        assertThrows(IllegalArgumentException.class, () -> salesService.returnItem(7, returnRequest));
        verify(saleItemRepository, never()).save(any(SaleItem.class));
        verify(productRepository, never()).save(any(Product.class));
    }

    private SaleRequestDTO request(int productId, String quantity, String unit) {
        SaleRequestDTO.SaleItemRequest item = new SaleRequestDTO.SaleItemRequest();
        item.setProductId(productId);
        item.setQuantity(new BigDecimal(quantity));
        item.setUnit(unit);

        SaleRequestDTO request = new SaleRequestDTO();
        request.setItems(List.of(item));
        return request;
    }

    private Product product(int id, String name, String price, String stock, String unit) {
        Product product = new Product();
        product.setId(id);
        product.setUserId(7);
        product.setName(name);
        product.setUnitType(unit);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(new BigDecimal(stock));
        return product;
    }
}
