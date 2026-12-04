package com.example.demoproject1loginpage.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import com.example.demoproject1loginpage.domain.CustomerOrder;

public class OrderResponse {
    private final Long id;
    private final BigDecimal total;
    private final String status;
    private final Instant createdAt;
    private final String customerUsername;
    private final List<Item> items;
    public OrderResponse(CustomerOrder order) {
        id = order.getId(); total = order.getTotal(); status = order.getStatus(); createdAt = order.getCreatedAt();
        customerUsername = order.getUser().getUsername();
        items = order.getItems().stream().map(Item::new).collect(Collectors.toList());
    }
    public Long getId() { return id; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public String getCustomerUsername() { return customerUsername; }
    public List<Item> getItems() { return items; }
    public static class Item {
        private final Long productId; private final String productName; private final BigDecimal unitPrice; private final Integer quantity;
        Item(com.example.demoproject1loginpage.domain.OrderItem item) {
            productId = item.getProductId(); productName = item.getProductName(); unitPrice = item.getUnitPrice(); quantity = item.getQuantity();
        }
        public Long getProductId() { return productId; }
        public String getProductName() { return productName; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public Integer getQuantity() { return quantity; }
    }
}
