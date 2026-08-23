package com.example.machinetest.repository;

import com.example.machinetest.entity.Product;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductRepository extends JpaRepository<Product, UUID> {

	Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
}