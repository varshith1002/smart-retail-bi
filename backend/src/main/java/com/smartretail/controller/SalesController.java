package com.smartretail.controller;

import com.smartretail.dto.ReturnRequestDTO;
import com.smartretail.dto.SaleRequestDTO;
import com.smartretail.dto.SaleResponseDTO;
import com.smartretail.service.SalesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @PostMapping
    public SaleResponseDTO createSale(@RequestAttribute("userId") Integer userId,
                                      @RequestBody SaleRequestDTO request) {
        return salesService.createSale(userId, request);
    }

    @PostMapping("/return")
    public SaleResponseDTO returnItem(@RequestAttribute("userId") Integer userId,
                                      @RequestBody ReturnRequestDTO request) {
        return salesService.returnItem(userId, request);
    }

    @GetMapping
    public List<SaleResponseDTO> getAllSales(@RequestAttribute("userId") Integer userId) {
        return salesService.getAllSales(userId);
    }

    @GetMapping("/recent")
    public List<SaleResponseDTO> getRecentSales(@RequestAttribute("userId") Integer userId) {
        return salesService.getRecentSales(userId);
    }
}
