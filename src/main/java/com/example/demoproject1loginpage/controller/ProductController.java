package com.example.demoproject1loginpage.controller;

import java.util.List;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.stream.Collectors;
import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demoproject1loginpage.domain.Category;
import com.example.demoproject1loginpage.domain.Product;
import com.example.demoproject1loginpage.dto.ProductRequest;
import com.example.demoproject1loginpage.dto.ProductPageResponse;
import com.example.demoproject1loginpage.repository.CategoryRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;
import com.example.demoproject1loginpage.repository.CartRepository;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartRepository cartRepository;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cartRepository = cartRepository;
    }

    @GetMapping("/products")
    public ProductPageResponse products(@RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        if (page < 0 || size < 1 || size > 50 || (minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)
                || (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalogue filters");
        }
        Comparator<Product> order;
        switch (sort.toLowerCase()) {
            case "price_asc": order = Comparator.comparing(Product::getPrice).thenComparing(Product::getId); break;
            case "price_desc": order = Comparator.comparing(Product::getPrice).reversed().thenComparing(Product::getId); break;
            case "popular": order = Comparator.comparing(Product::getSalesCount).reversed().thenComparing(Product::getId); break;
            case "newest": order = Comparator.comparing(Product::getCreatedAt).reversed().thenComparing(Product::getId, Comparator.reverseOrder()); break;
            default: throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort option");
        }
        String term = search == null ? "" : search.trim().toLowerCase();
        if (term.length() > 100 || (categoryId != null && categoryId < 1))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalogue filters");
        List<Product> filtered = productRepository.findAll().stream()
                .filter(p -> term.isEmpty() || p.getName().toLowerCase().contains(term)
                        || (p.getDescription() != null && p.getDescription().toLowerCase().contains(term)))
                .filter(p -> categoryId == null || categoryId.equals(p.getCategory().getId()))
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .sorted(order).collect(Collectors.toList());
        int from = (int) Math.min((long) page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        int totalPages = (int) Math.ceil(filtered.size() / (double) size);
        return new ProductPageResponse(filtered.subList(from, to), filtered.size(), totalPages, page, size);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> product(@PathVariable Long id) {
        return productRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public List<Category> categories() { return categoryRepository.findAll(); }

    @PostMapping("/admin/products")
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        return categoryRepository.findById(request.getCategoryId()).map(category -> {
            Product product = new Product();
            apply(product, request, category);
            return ResponseEntity.status(HttpStatus.CREATED).body(productRepository.save(product));
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown category"));
    }

    @PutMapping("/admin/products/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = productRepository.findById(id).orElse(null);
        Category category = categoryRepository.findById(request.getCategoryId()).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();
        if (category == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown category");
        apply(product, request, category);
        return ResponseEntity.ok(productRepository.save(product));
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) return ResponseEntity.notFound().build();
        if (cartRepository.existsByItemsProductId(id))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT, "Product is currently in a cart");
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void apply(Product product, ProductRequest request, Category category) {
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);
    }
}
