package com.example.demoproject1loginpage.controller;

import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.example.demoproject1loginpage.dto.CartItemRequest;
import com.example.demoproject1loginpage.dto.CartResponse;
import com.example.demoproject1loginpage.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService carts;
    public CartController(CartService carts) { this.carts = carts; }
    @GetMapping public CartResponse get(java.security.Principal principal) { return carts.get(principal.getName()); }
    @PostMapping("/items/{productId}")
    public CartResponse add(java.security.Principal principal, @PathVariable Long productId, @Valid @RequestBody CartItemRequest request) {
        return carts.add(principal.getName(), productId, request.getQuantity());
    }
    @PutMapping("/items/{productId}")
    public CartResponse update(java.security.Principal principal, @PathVariable Long productId, @Valid @RequestBody CartItemRequest request) {
        return carts.update(principal.getName(), productId, request.getQuantity());
    }
    @DeleteMapping("/items/{productId}")
    public CartResponse remove(java.security.Principal principal, @PathVariable Long productId) { return carts.remove(principal.getName(), productId); }
}
