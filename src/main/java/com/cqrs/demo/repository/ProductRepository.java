package com.cqrs.demo.repository;

import com.cqrs.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    // CQRS Batch Sync given time ke baad updated data dega
    List<Product> findByUpdatedAtAfter(LocalDateTime time);
}