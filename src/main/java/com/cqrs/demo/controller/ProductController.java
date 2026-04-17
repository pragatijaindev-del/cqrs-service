package com.cqrs.demo.controller;

import com.cqrs.demo.dto.*;
import com.cqrs.demo.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor 
public class ProductController {

   
    private final ProductService service;

    // CREATE (WRITE → Master DB)
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO response = service.createProduct(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // READ (READ → Replica DB)
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {

        List<ProductResponseDTO> products = service.getAllProducts();

        return ResponseEntity.ok(products);
    }

    // UPDATE (WRITE → Master DB)
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO dto) {

        ProductResponseDTO updated = service.updateProduct(id, dto);

        return ResponseEntity.ok(updated);
    }

    // DELETE (WRITE → Master DB)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        service.deleteProduct(id);

        return ResponseEntity.noContent().build(); 
    }
}