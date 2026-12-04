package com.example.demoproject1loginpage.controller;

import java.util.List;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.demoproject1loginpage.dto.CheckoutRequest;
import com.example.demoproject1loginpage.dto.OrderResponse;
import com.example.demoproject1loginpage.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }
    @PostMapping("/checkout") @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(java.security.Principal principal, @Valid @RequestBody CheckoutRequest request) {
        return orders.checkout(principal.getName(), request.getCheckoutToken());
    }
    @GetMapping public List<OrderResponse> history(java.security.Principal principal) { return orders.history(principal.getName()); }
    @GetMapping("/{id}") public OrderResponse detail(java.security.Principal principal, @PathVariable Long id) {
        return orders.detail(principal.getName(), id);
    }
}
