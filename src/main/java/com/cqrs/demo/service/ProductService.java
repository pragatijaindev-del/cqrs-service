package com.cqrs.demo.service;

import com.cqrs.demo.dto.ProductRequestDTO;
import com.cqrs.demo.dto.ProductResponseDTO;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.exception.NotDeliverableException;
import com.cqrs.demo.exception.OutOfStockException;
import com.cqrs.demo.exception.ProductNotFoundException;
import com.cqrs.demo.repository.write.WriteRepository;
import com.cqrs.demo.repository.read.ReadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final WriteRepository writeRepository;
    private final ReadRepository readRepository;

    // WRITE DB
    @Transactional(transactionManager = "writeTransactionManager")
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {

        log.info("Creating product : {}", dto);

        if (dto.getQuantity() == 0) {
            throw new OutOfStockException(dto.getName());
        }

        Product product = new Product();

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());

        Product saved = writeRepository.save(product);

        log.info("Product saved in WRITE DB with id: {}",
                saved.getId());

        return mapToResponse(saved);
    }

    // READ DB
    @Transactional(
            transactionManager = "readTransactionManager",
            readOnly = true
    )
    public List<ProductResponseDTO> getAllProducts() {

        log.info("Fetching products from READ DB");

        return readRepository.findAllByIsDeletedFalse()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // WRITE DB
    @Transactional(transactionManager = "writeTransactionManager")
    public ProductResponseDTO updateProduct(
            Long id,
            ProductRequestDTO dto
    ) {

        Product product = writeRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());

        Product updated = writeRepository.save(product);

        log.info("Product updated successfully for id: {}",
                id);

        return mapToResponse(updated);
    }

    // WRITE DB
    @Transactional(transactionManager = "writeTransactionManager")
    public void deleteProduct(Long id) {

        Product product = writeRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));

        product.setDeleted(true);

        writeRepository.save(product);

        log.info("Product soft deleted successfully for id: {}",
                id);
    }

    public void validateDelivery(String location) {

        if (!"MUMBAI".equalsIgnoreCase(location)) {

            throw new NotDeliverableException(location);
        }
    }

    private ProductResponseDTO mapToResponse(Product product) {

        ProductResponseDTO dto =
                new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());

        return dto;
    }
}