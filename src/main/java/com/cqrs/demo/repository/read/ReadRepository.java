package com.cqrs.demo.repository.read;

import com.cqrs.demo.entity.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ReadRepository
        extends JpaRepository<Product, Long> {

    // Fetch active products from READ DB
    List<Product> findAllByIsDeletedFalse();

    // UPSERT(insert+upate+sync into READ DB)
    @Transactional(transactionManager = "readTransactionManager")
    @Modifying // Needed for write operations tells spring data jpa that this query will modify data
    //execute native SQL query to perform UPSERT operation
    @Query(value = """
            INSERT INTO products (
                id,
                name,
                description,
                price,
                quantity,
                created_at,
                updated_at,
                is_deleted
            )
            
            VALUES ( 
                :#{#p.id},
                :#{#p.name},
                :#{#p.description},
                :#{#p.price},
                :#{#p.quantity},
                :#{#p.createdAt},
                :#{#p.updatedAt},
                :#{#p.deleted}
            )
            ON DUPLICATE KEY UPDATE
                name = VALUES(name),
                description = VALUES(description),
                price = VALUES(price),
                quantity = VALUES(quantity),
                updated_at = VALUES(updated_at),
                is_deleted = VALUES(is_deleted)
            """, nativeQuery = true)
    void upsert(@Param("p") Product product);
}

