package com.example.demoproject1loginpage.dto;

import java.math.BigDecimal;

public class StoreStatsResponse {
    private final long products, categories, customers, orders, lowStockProducts;
    private final BigDecimal grossSales;
    public StoreStatsResponse(long products, long categories, long customers, long orders, long lowStockProducts, BigDecimal grossSales) {
        this.products = products; this.categories = categories; this.customers = customers; this.orders = orders;
        this.lowStockProducts = lowStockProducts; this.grossSales = grossSales;
    }
    public long getProducts() { return products; }
    public long getCategories() { return categories; }
    public long getCustomers() { return customers; }
    public long getOrders() { return orders; }
    public long getLowStockProducts() { return lowStockProducts; }
    public BigDecimal getGrossSales() { return grossSales; }
}
