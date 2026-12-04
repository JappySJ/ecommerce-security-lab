package com.example.demoproject1loginpage.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {
    private final List<CartLine> items;
    private final BigDecimal total;
    public CartResponse(List<CartLine> items, BigDecimal total) { this.items = items; this.total = total; }
    public List<CartLine> getItems() { return items; }
    public BigDecimal getTotal() { return total; }
    public static class CartLine {
        private final Long productId;
        private final String name;
        private final BigDecimal price;
        private final int quantity;
        private final BigDecimal subtotal;
        public CartLine(Long productId, String name, BigDecimal price, int quantity) {
            this.productId = productId; this.name = name; this.price = price; this.quantity = quantity;
            this.subtotal = price.multiply(BigDecimal.valueOf(quantity));
        }
        public Long getProductId() { return productId; }
        public String getName() { return name; }
        public BigDecimal getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
