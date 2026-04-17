package com.cqrs.demo.repository;

import com.cqrs.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	
// for search functionality,will run on read DB ,this will ignore partial match or ignore case
    List<Product> findByNameContainingIgnoreCase(String name);

// this will give last time updated data
    List<Product> findByUpdatedAtAfter(LocalDateTime time);

	
	
}
