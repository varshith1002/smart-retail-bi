package com.smartretail.controller;

import com.smartretail.dto.ProductDTO;
import com.smartretail.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products?name=&category=&stockStatus=
    @GetMapping
    public List<ProductDTO> getProducts(@RequestAttribute("userId") Integer userId,
                                        @RequestParam(required = false) String name,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false) String stockStatus) {
        return productService.getProducts(userId, name, category, stockStatus);
    }

    @GetMapping("/{id}")
    public ProductDTO getById(@RequestAttribute("userId") Integer userId,
                              @PathVariable Integer id) {
        return productService.getById(userId, id);
    }

    @PostMapping
    public ProductDTO create(@RequestAttribute("userId") Integer userId,
                             @RequestBody ProductDTO dto) {
        return productService.create(userId, dto);
    }

    @PutMapping("/{id}")
    public ProductDTO update(@RequestAttribute("userId") Integer userId,
                             @PathVariable Integer id,
                             @RequestBody ProductDTO dto) {
        return productService.update(userId, id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@RequestAttribute("userId") Integer userId,
                                                      @PathVariable Integer id) {
        productService.delete(userId, id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully."));
    }
}
