package com.smartretail.service;

import com.smartretail.dto.ReturnRequestDTO;
import com.smartretail.dto.SaleRequestDTO;
import com.smartretail.dto.SaleResponseDTO;
import com.smartretail.model.Product;
import com.smartretail.model.Sale;
import com.smartretail.model.SaleItem;
import com.smartretail.repository.ProductRepository;
import com.smartretail.repository.SaleItemRepository;
import com.smartretail.repository.SaleRepository;
import com.smartretail.util.UnitConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalesService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final SaleItemRepository saleItemRepository;
    private final UnitConverter unitConverter = new UnitConverter();

    public SalesService(SaleRepository saleRepository, ProductRepository productRepository,
                        SaleItemRepository saleItemRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.saleItemRepository = saleItemRepository;
    }

    @Transactional
    public SaleResponseDTO createSale(Integer userId, SaleRequestDTO request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Please add at least one product to the sale.");
        }

        Sale sale = new Sale();
        sale.setUserId(userId);
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotalAmount(BigDecimal.ZERO);

        List<SaleItem> saleItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (SaleRequestDTO.SaleItemRequest itemReq : request.getItems()) {
            if (itemReq.getProductId() == null) {
                throw new IllegalArgumentException("Product is required.");
            }
            if (itemReq.getQuantity() == null || itemReq.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0.");
            }

            Product product = productRepository.findByIdAndUserId(itemReq.getProductId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found."));

            String baseUnit = unitConverter.normalizeBaseUnit(product.getUnitType());
            product.setUnitType(baseUnit);
            String displayUnit = unitConverter.resolveDisplayUnit(itemReq.getUnit(), baseUnit);
            BigDecimal baseQuantity = unitConverter.toBase(itemReq.getQuantity(), displayUnit);
            BigDecimal displayQuantity = itemReq.getQuantity().setScale(3, java.math.RoundingMode.HALF_UP);

            BigDecimal available = nvl(product.getStockQuantity());
            if (available.compareTo(baseQuantity) < 0) {
                throw new IllegalArgumentException(
                        "Insufficient stock for " + product.getName() +
                        ". Available: " + available.stripTrailingZeros().toPlainString() + " " + baseUnit);
            }

            BigDecimal lineTotal = unitConverter.money(product.getPrice().multiply(baseQuantity));

            product.setStockQuantity(available.subtract(baseQuantity).setScale(3, java.math.RoundingMode.HALF_UP));
            productRepository.save(product);

            SaleItem saleItem = new SaleItem();
            saleItem.setSale(sale);
            saleItem.setProduct(product);
            saleItem.setQuantity(baseQuantity);
            saleItem.setDisplayQuantity(displayQuantity);
            saleItem.setDisplayUnit(displayUnit);
            saleItem.setUnitPrice(product.getPrice());
            saleItem.setLineTotal(lineTotal);
            saleItem.setReturnedQuantity(BigDecimal.ZERO);
            saleItems.add(saleItem);

            total = total.add(lineTotal);
        }

        sale.setItems(saleItems);
        sale.setTotalAmount(unitConverter.money(total));
        return toResponse(saleRepository.save(sale));
    }

    /** Returns one bill line to stock. The original sale stays unchanged. */
    @Transactional
    public SaleResponseDTO returnItem(Integer userId, ReturnRequestDTO request) {
        if (request.getSaleItemId() == null) {
            throw new IllegalArgumentException("Select an item from the bill.");
        }
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Return quantity must be greater than 0.");
        }

        SaleItem item = saleItemRepository.findByIdAndSaleUserId(request.getSaleItemId(), userId)
                .orElseThrow(() -> new IllegalArgumentException("Bill item not found."));

        String displayUnit = item.getDisplayUnit() == null
                ? UnitConverter.UNIT
                : item.getDisplayUnit().trim().toUpperCase();
        BigDecimal returnedBase = unitConverter.toBase(request.getQuantity(), displayUnit);
        BigDecimal soldBase = nvl(item.getQuantity());
        BigDecimal alreadyReturned = nvl(item.getReturnedQuantity());
        BigDecimal remaining = soldBase.subtract(alreadyReturned);

        if (returnedBase.compareTo(remaining) > 0) {
            throw new IllegalArgumentException(
                    "Cannot return more than the remaining " +
                    unitConverter.fromBase(remaining, displayUnit).stripTrailingZeros().toPlainString() +
                    " " + displayUnit + " on this bill line.");
        }

        item.setReturnedQuantity(alreadyReturned.add(returnedBase).setScale(3, java.math.RoundingMode.HALF_UP));
        saleItemRepository.save(item);

        Product product = item.getProduct();
        if (product == null || !userId.equals(product.getUserId())) {
            throw new IllegalArgumentException("Bill item not found.");
        }
        product.setStockQuantity(nvl(product.getStockQuantity()).add(returnedBase)
                .setScale(3, java.math.RoundingMode.HALF_UP));
        productRepository.save(product);

        return toResponse(item.getSale());
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getAllSales(Integer userId) {
        return saleRepository.findByUserId(userId)
                .stream()
                .sorted(Comparator.comparing(Sale::getSaleDate).reversed())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getRecentSales(Integer userId) {
        return saleRepository.findTop5ByUserIdOrderBySaleDateDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private SaleResponseDTO toResponse(Sale sale) {
        SaleResponseDTO dto = new SaleResponseDTO();
        dto.setId(sale.getId());
        dto.setSaleDate(sale.getSaleDate());
        dto.setTotalAmount(nvl(sale.getTotalAmount()));

        List<SaleResponseDTO.SaleLineDTO> lines = new ArrayList<>();
        BigDecimal returnedTotal = BigDecimal.ZERO;

        if (sale.getItems() != null) {
            for (SaleItem item : sale.getItems()) {
                SaleResponseDTO.SaleLineDTO line = new SaleResponseDTO.SaleLineDTO();
                String displayUnit = item.getDisplayUnit() == null ? UnitConverter.UNIT : item.getDisplayUnit();
                BigDecimal soldBase = nvl(item.getQuantity());
                BigDecimal displayQuantity = item.getDisplayQuantity() == null
                        ? unitConverter.fromBase(soldBase, displayUnit)
                        : item.getDisplayQuantity();
                BigDecimal returnedBase = nvl(item.getReturnedQuantity());
                BigDecimal netBase = soldBase.subtract(returnedBase);
                BigDecimal returnedAmount = unitConverter.money(nvl(item.getUnitPrice()).multiply(returnedBase));
                BigDecimal netLineTotal = nvl(item.getLineTotal()).subtract(returnedAmount);
                if (netLineTotal.compareTo(BigDecimal.ZERO) < 0) {
                    netLineTotal = BigDecimal.ZERO;
                }

                line.setId(item.getId());
                line.setProductId(item.getProduct() == null ? null : item.getProduct().getId());
                line.setProductName(item.getProduct() == null ? "Product" : item.getProduct().getName());
                line.setQuantity(soldBase);
                line.setDisplayQuantity(displayQuantity);
                line.setDisplayUnit(displayUnit);
                line.setUnitPrice(nvl(item.getUnitPrice()));
                line.setLineTotal(nvl(item.getLineTotal()));
                line.setReturnedQuantity(returnedBase);
                line.setReturnedDisplayQuantity(unitConverter.fromBase(returnedBase, displayUnit));
                line.setNetQuantity(netBase);
                line.setNetDisplayQuantity(unitConverter.fromBase(netBase, displayUnit));
                line.setReturnedAmount(returnedAmount);
                line.setNetLineTotal(unitConverter.money(netLineTotal));

                lines.add(line);
                returnedTotal = returnedTotal.add(returnedAmount);
            }
        }

        returnedTotal = unitConverter.money(returnedTotal);
        dto.setItems(lines);
        dto.setReturnedAmount(returnedTotal);
        dto.setNetTotal(unitConverter.money(nvl(sale.getTotalAmount()).subtract(returnedTotal)));
        return dto;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
