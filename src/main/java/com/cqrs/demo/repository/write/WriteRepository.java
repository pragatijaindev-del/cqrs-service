package com.cqrs.demo.repository.write;

import com.cqrs.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WriteRepository
        extends JpaRepository<Product, Long> {

    // Fetch updated records for scheduler sync
    List<Product> findByUpdatedAtAfter(LocalDateTime time);

    // Fetch active product
    Optional<Product> findByIdAndIsDeletedFalse(Long id);
}

