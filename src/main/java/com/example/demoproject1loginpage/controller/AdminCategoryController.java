package com.example.demoproject1loginpage.controller;

import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.example.demoproject1loginpage.domain.Category;
import com.example.demoproject1loginpage.dto.CategoryRequest;
import com.example.demoproject1loginpage.repository.CategoryRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {
    private final CategoryRepository categories;
    private final ProductRepository products;
    public AdminCategoryController(CategoryRepository categories, ProductRepository products) {
        this.categories = categories; this.products = products;
    }
    @PostMapping
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest request) {
        String name = request.getName().trim();
        if (categories.findByNameIgnoreCase(name).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        Category category = new Category(); category.setName(name);
        return ResponseEntity.status(HttpStatus.CREATED).body(categories.save(category));
    }
    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        Category category = categories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String name = request.getName().trim();
        if (categories.findByNameIgnoreCase(name).filter(found -> !found.getId().equals(id)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        category.setName(name); return categories.save(category);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!categories.existsById(id)) return ResponseEntity.notFound().build();
        if (products.existsByCategoryId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Category still has products");
        categories.deleteById(id); return ResponseEntity.noContent().build();
    }
}
