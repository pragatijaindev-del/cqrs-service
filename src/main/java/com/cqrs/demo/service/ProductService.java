package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.dto.*;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.exception.*;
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

        log.info("Creating product : {}", dto);

        return dbExecutor.execute(DBType.WRITE, () -> {

            log.info("Executing create request in WRITE DB");

            if (dto.getQuantity() == 0) {
                throw new OutOfStockException(dto.getName());
            }

            Product product = new Product();
            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setQuantity(dto.getQuantity());

            Product saved = repository.save(product);

            log.info("Product saved in WRITE DB with id: {}", saved.getId());

            return mapToResponse(saved);
        });
    }

    
    
    public List<ProductResponseDTO> getAllProducts() {

        log.info("Fetching all products");

        return dbExecutor.execute(DBType.READ, () -> {

            log.info("Executing get product on READ DB");

            List<Product> products = repository.findAllByIsDeletedFalse();

            log.info("Fetched {} records from READ DB", products.size());

            return products.stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        });
    }

    
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        log.info("Updating product: {}", id);

        return dbExecutor.execute(DBType.WRITE, () -> {

            log.info("Executing update on WRITE DB for id: {}", id);

           
            Product product = repository.findByIdAndIsDeletedFalse( id)
                    .orElseThrow(() -> new ProductNotFoundException(id));

            if (dto.getQuantity() == 0) {
                throw new OutOfStockException(dto.getName());
            }

            product.setName(dto.getName());
            product.setDescription(dto.getDescription());
            product.setPrice(dto.getPrice());
            product.setQuantity(dto.getQuantity());

            Product updated = repository.save(product);

            log.info("Product updated successfully for id: {}", id);

            return mapToResponse(updated);
        });
    }

 
    public void deleteProduct(Long id) {

        log.info("Deleting product with id: {}", id);

        dbExecutor.execute(DBType.WRITE, () -> {

            log.info("Executing delete on WRITE DB for id: {}", id);

            
            Product product = repository.findByIdAndIsDeletedFalse(  id)
                    .orElseThrow(() -> new ProductNotFoundException(id));

            
            product.setDeleted(true);
            repository.save(product);

            log.info("Product soft deleted successfully for id: {}", id);

            return null;
        });
    }

 
    public void validateDelivery(String location) {

        log.info("Validating delivery for location: {}", location);

        if (!"MUMBAI".equalsIgnoreCase(location)) {
            throw new NotDeliverableException(location);
        }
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