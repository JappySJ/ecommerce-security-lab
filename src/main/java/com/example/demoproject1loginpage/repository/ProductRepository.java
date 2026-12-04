package com.example.demoproject1loginpage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.demoproject1loginpage.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByNameIgnoreCase(String name);
    boolean existsByCategoryId(Long categoryId);
}
