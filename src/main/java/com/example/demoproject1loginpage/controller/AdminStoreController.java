package com.example.demoproject1loginpage.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demoproject1loginpage.domain.Role;
import com.example.demoproject1loginpage.dto.OrderResponse;
import com.example.demoproject1loginpage.dto.StoreStatsResponse;
import com.example.demoproject1loginpage.repository.CategoryRepository;
import com.example.demoproject1loginpage.repository.OrderRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;
import com.example.demoproject1loginpage.repository.UserRepository;
import com.example.demoproject1loginpage.service.OrderService;

@RestController
@RequestMapping("/api/admin")
public class AdminStoreController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final OrderRepository orders;
    private final UserRepository users;
    private final OrderService orderService;
    public AdminStoreController(ProductRepository products, CategoryRepository categories, OrderRepository orders,
                                UserRepository users, OrderService orderService) {
        this.products = products; this.categories = categories; this.orders = orders; this.users = users; this.orderService = orderService;
    }
    @GetMapping("/orders") public List<OrderResponse> orders() { return orderService.allOrders(); }
    @GetMapping("/stats") public StoreStatsResponse stats() {
        long lowStock = products.findAll().stream().filter(product -> product.getStock() <= 5).count();
        return new StoreStatsResponse(products.count(), categories.count(), users.countByRole(Role.CUSTOMER),
                orders.count(), lowStock, orderService.grossSales());
    }
}
