package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.dto.*;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory; 
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;
    private final DBExecutor dbExecutor;

    
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {

        log.info("Service: Creating product : {}", dto);

        return dbExecutor.execute(DBType.WRITE, () -> {

            log.info("executing create request in write db");

            Product product = new Product();
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setQuantity(dto.getQuantity());

            Product saved = repository.save(product);

            log.info("Product saved in write db with id: {}", saved.getId());

            return mapToResponse(saved);
        });
    }

    
    public List<ProductResponseDTO> getAllProducts() {

        log.info("Service: Fetching all products");

        return dbExecutor.execute(DBType.READ, () -> {

            log.info("Executing READ on READ DB");

            List<Product> products = repository.findAll();

            log.info("Fetched {} records from READ DB", products.size());

            return products.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        });
    }

  
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        log.info(" Updating product with id: {}", id);

        return dbExecutor.execute(DBType.WRITE, () -> {

            log.info("executing update on write db for id: {}", id);

            Product product = repository.findById(id)
                    .orElseThrow(() -> {
                        log.error("product not found with this  id: {}", id);
                        return new RuntimeException("Product not found");
                    });

            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setQuantity(dto.getQuantity());

            Product updated = repository.save(product);

            log.info("Product updated successfully for this id: {}", id);

            return mapToResponse(updated);
        });
    }

    // DELETE (WRITE)
    public void deleteProduct(Long id) {

        log.info(" Deleting product with this id: {}", id);

        dbExecutor.execute(DBType.WRITE, () -> {

            log.info("Executing delete on write db for id: {}", id);

            Product product = repository.findById(id)
                    .orElseThrow(() -> {
                        log.error("product not found for delete with id: {}", id);
                        return new RuntimeException("Product not found");
                    });

            repository.delete(product);

            log.info("product deleted successfully for id: {}", id);

            return null;
        });
    }

   
    private ProductResponseDTO mapToResponse(Product product) {

        log.debug("Mapping Product entity to DTO for id: {}", product.getId());

        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());

        return dto;
    }
}