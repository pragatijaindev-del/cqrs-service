package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.dto.*;
import com.cqrs.demo.entity.Product;
import com.cqrs.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

	@Autowired
	private ProductRepository repository;

	@Autowired
	private DBExecutor dbExecutor;

	public ProductResponseDTO createProduct(ProductRequestDTO dto) {

		return dbExecutor.execute(DBType.WRITE, () -> {

			Product product = new Product();
			product.setName(dto.getName());
			product.setDescription(dto.getDescription());
			product.setPrice(dto.getPrice());
			product.setQuantity(dto.getQuantity());

			Product saved = repository.save(product);

			return mapToResponse(saved);
		});
	}


	public List<ProductResponseDTO> getAllProducts() {

        return dbExecutor.execute(DBType.READ,
                () -> repository.findAll() 
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()));
    }

	public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

		return dbExecutor.execute(DBType.WRITE, () -> {

			Product product = repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));

			product.setName(dto.getName());
			product.setDescription(dto.getDescription());
			product.setPrice(dto.getPrice());
			product.setQuantity(dto.getQuantity());

			return mapToResponse(repository.save(product));
		});
	}

	public String deleteProduct(Long id) {

		return dbExecutor.execute(DBType.WRITE, () -> {

			Product product = repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));

			repository.delete(product);

			return "Product deleted successfully";
		});
	}

	// ---------------- MAPPER ----------------
	private ProductResponseDTO mapToResponse(Product product) {

		ProductResponseDTO dto = new ProductResponseDTO();
		dto.setId(product.getId());
		dto.setName(product.getName());
		dto.setPrice(product.getPrice());

		return dto;
	}
}