package com.cqrs.demo.controller;

import com.cqrs.demo.dto.*;
import com.cqrs.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; // logging
import org.slf4j.LoggerFactory; // logging
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

   
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO dto) {

        log.info(" Creating product: {}", dto); 

        ProductResponseDTO response = service.createProduct(dto);

        log.info("Product created successfully with id: {}", response.getId()); 

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

 
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {

        log.info("GET  products from READ DB"); 

        List<ProductResponseDTO> products = service.getAllProducts();

        log.info("Fetched {} products from READ DB", products.size()); 

        return ResponseEntity.ok(products);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {

        log.info("Updating product", id); 

        ProductResponseDTO updated = service.updateProduct(id, dto);

        log.info("Product updated successfully for id: {}", id); 

        return ResponseEntity.ok(updated);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        log.info(" Deleting product", id); 

        service.deleteProduct(id);

        log.info("Product deleted successfully for id: {}", id); 

        return ResponseEntity.noContent().build();
    }
}