package com.database.demo;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String password;
    @Column(unique = true)
    public String username;
    public String role;
    @CreationTimestamp 
    public LocalDateTime created_at;
    @CreationTimestamp
    public LocalDateTime updated_at;
}
