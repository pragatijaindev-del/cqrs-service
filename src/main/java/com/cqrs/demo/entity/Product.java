package com.cqrs.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Double price;

    private Integer quantity;
    
    @Column(name = "is_deleted")
    private boolean isDeleted = false;

    

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Automatically set timestamps on insert
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();  
        this.updatedAt = LocalDateTime.now();  
    }

    // Automatically update timestamp on update
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();  
    }
}