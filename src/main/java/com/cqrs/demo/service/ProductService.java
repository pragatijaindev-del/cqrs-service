package com.cqrs.demo.service;

import com.cqrs.demo.dto.ProductRequestDTO;
import com.cqrs.demo.dto.ProductResponseDTO;
import com.cqrs.demo.entity.Product;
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
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {// This method creates a new product in the WRITE DB. It checks if the quantity is zero and throws an exception if it is. Otherwise, it saves the product and returns a response DTO.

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
            transactionManager = "readTransactionManager",// This method fetches all active products from the READ DB. It is marked as read-only to optimize performance and prevent accidental modifications to the database.
            readOnly = true
    )
    public List<ProductResponseDTO> getAllProducts() {

        log.info("Fetching products from READ DB");

        return readRepository.findAllByIsDeletedFalse()// fetch active products from READ DB
                .stream()// convert each product entity to a response DTO
                .map(this::mapToResponse)// map each product to a response DTO
                .toList();// collect the results into a list and return
    }

    // WRITE DB
    @Transactional(transactionManager = "writeTransactionManager")// This method updates an existing product in the WRITE DB. It first checks if the product exists and is not deleted. If the product is found, it updates the fields and saves it back to the database. Finally, it returns a response DTO with the updated information.
    public ProductResponseDTO updateProduct(
            Long id,
            ProductRequestDTO dto
    ) {

        Product product = writeRepository
                .findByIdAndIsDeletedFalse(id)// fetch the product by id from WRITE DB, ensuring it is not marked as deleted
                .orElseThrow(() ->//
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

        product.setDeleted(true);// mark the product as deleted instead of physically removing it from the database

        writeRepository.save(product);

        log.info("Product soft deleted successfully for id: {}",
                id);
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