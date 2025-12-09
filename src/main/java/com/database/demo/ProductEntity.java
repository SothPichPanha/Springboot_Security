package com.database.demo;

import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;
    public String description;
    public Double price;
    public String imagePath;

    @CreationTimestamp
    public LocalDateTime createdAt;

    @CreationTimestamp
    public LocalDateTime updatedAt;

    public ProductEntity() {} 
    public ProductEntity(String name, String description, Double price, String imagePath) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imagePath = imagePath;
    }
     @ManyToOne
    @JoinColumn(name ="user_id")
    public UserEntity user;
    
}
