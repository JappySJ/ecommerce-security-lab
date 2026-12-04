package com.example.demoproject1loginpage.dto;

import java.util.List;
import com.example.demoproject1loginpage.domain.Product;

public class ProductPageResponse {
    private final List<Product> items;
    private final long totalItems;
    private final int totalPages;
    private final int page;
    private final int size;
    public ProductPageResponse(List<Product> items, long totalItems, int totalPages, int page, int size) {
        this.items = items; this.totalItems = totalItems; this.totalPages = totalPages; this.page = page; this.size = size;
    }
    public List<Product> getItems() { return items; }
    public long getTotalItems() { return totalItems; }
    public int getTotalPages() { return totalPages; }
    public int getPage() { return page; }
    public int getSize() { return size; }
}
