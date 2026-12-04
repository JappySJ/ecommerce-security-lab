package com.example.demoproject1loginpage.config;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demoproject1loginpage.domain.Category;
import com.example.demoproject1loginpage.domain.Product;
import com.example.demoproject1loginpage.domain.Role;
import com.example.demoproject1loginpage.domain.User;
import com.example.demoproject1loginpage.repository.CategoryRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;
import com.example.demoproject1loginpage.repository.UserRepository;

@Configuration
public class DemoDataConfig {
    @Bean
    CommandLineRunner demoData(CategoryRepository categories, ProductRepository products,
                               UserRepository users, PasswordEncoder encoder) {
        return args -> {
            Category electronics = getOrCreateCategory("Electronics", categories);
            Category workspace = getOrCreateCategory("Workspace", categories);
            Category apparel = getOrCreateCategory("Apparel", categories);
            Category outdoor = getOrCreateCategory("Outdoor", categories);
            Category home = getOrCreateCategory("Home", categories);
            Category fitness = getOrCreateCategory("Fitness", categories);

            product("Wireless Mouse", "Compact wireless mouse with quiet clicks and an ergonomic shape.", "24.99", 30, electronics, products);
            product("Mechanical Keyboard", "Hot-swappable mechanical keyboard with warm white backlighting.", "79.99", 20, electronics, products);
            product("USB-C Hub", "Seven-port USB-C hub with HDMI, card reader and pass-through power.", "49.50", 25, electronics, products);
            product("Studio Headphones", "Closed-back over-ear headphones tuned for clear everyday listening.", "89.00", 17, electronics, products);
            product("27-inch Monitor", "QHD IPS monitor with an adjustable stand and slim bezels.", "289.00", 8, electronics, products);
            product("HD Webcam", "1080p webcam with autofocus, dual microphones and a privacy shutter.", "54.95", 19, electronics, products);

            product("Laptop Stand", "Adjustable aluminium stand that lifts your screen to eye level.", "34.00", 18, workspace, products);
            product("LED Desk Lamp", "Dimmable desk lamp with a flexible neck and warm-to-cool light.", "29.95", 22, workspace, products);
            product("Felt Desk Mat", "Soft felt desk mat with a non-slip base and stitched edges.", "22.00", 31, workspace, products);
            product("Task Chair", "Supportive mesh task chair with adjustable height and lumbar support.", "219.00", 6, workspace, products);
            product("Cable Organizer Set", "Reusable silicone cable clips to keep charging cords tidy.", "12.50", 45, workspace, products);
            product("USB Microphone", "Plug-and-play USB microphone for clear calls and home recording.", "69.00", 12, workspace, products);

            product("Classic T-Shirt", "Midweight organic cotton tee with a relaxed everyday fit.", "19.99", 40, apparel, products);
            product("Zip Hoodie", "Soft heavyweight zip hoodie with a brushed interior.", "44.99", 28, apparel, products);
            product("Canvas Cap", "Six-panel cotton cap with an adjustable brass buckle.", "24.00", 23, apparel, products);
            product("Everyday Socks, 3-Pack", "Breathable cotton-blend crew socks with cushioned soles.", "16.00", 36, apparel, products);
            product("Field Jacket", "Lightweight water-resistant jacket with four practical pockets.", "98.00", 9, apparel, products);
            product("Relaxed Joggers", "Tapered cotton joggers with a soft waistband and deep pockets.", "39.50", 21, apparel, products);

            product("Travel Backpack", "Water-resistant 18L backpack with a padded laptop sleeve.", "59.99", 15, outdoor, products);
            product("Insulated Bottle", "Leakproof stainless steel bottle that keeps drinks cold for hours.", "28.00", 26, outdoor, products);
            product("Compact Daypack", "Packable daypack with a breathable back panel and key clip.", "42.00", 14, outdoor, products);
            product("Rechargeable Camp Lantern", "Warm-glow rechargeable lantern with three brightness settings.", "36.00", 11, outdoor, products);
            product("Travel Mug", "Double-wall travel mug with a secure, easy-clean lid.", "21.50", 32, outdoor, products);
            product("All-Weather Umbrella", "Compact wind-resistant umbrella with a one-touch open button.", "31.00", 16, outdoor, products);

            product("Canvas Tote", "Reusable heavyweight canvas tote with reinforced shoulder straps.", "14.50", 35, home, products);
            product("Ceramic Planter", "Hand-finished stoneware planter with a matching drainage tray.", "32.00", 13, home, products);
            product("Woven Throw Blanket", "Textured cotton throw blanket for a sofa or reading chair.", "68.00", 7, home, products);
            product("Oak Shelf", "Minimal solid-oak floating shelf with concealed wall fixings.", "74.00", 5, home, products);
            product("Cedar Candle", "Small-batch soy candle with cedar, citrus and amber notes.", "26.00", 20, home, products);
            product("Stoneware Vase", "Sculptural matte-glaze vase sized for a small arrangement.", "39.00", 10, home, products);

            product("Everyday Yoga Mat", "Grippy 5mm yoga mat with alignment marks and a carry strap.", "48.00", 18, fitness, products);
            product("Dumbbell Pair, 5 kg", "Textured cast-iron dumbbells sold as a matched pair.", "54.00", 8, fitness, products);
            product("Resistance Band Set", "Five resistance levels with a door anchor and storage pouch.", "27.00", 24, fitness, products);
            product("Cork Yoga Blocks", "Pair of supportive natural cork blocks with rounded edges.", "25.00", 16, fitness, products);
            product("Foam Roller", "Medium-density textured roller for warm-ups and recovery.", "34.00", 12, fitness, products);
            product("Speed Jump Rope", "Adjustable cable jump rope with smooth-bearing handles.", "18.00", 29, fitness, products);

            if (users.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                users.save(admin);
            }
        };
    }

    private Category getOrCreateCategory(String name, CategoryRepository repository) {
        return repository.findByName(name).orElseGet(() -> category(name, repository));
    }

    private Category category(String name, CategoryRepository repository) {
        Category category = new Category();
        category.setName(name);
        return repository.save(category);
    }

    private void product(String name, String description, String price, int stock,
                         Category category, ProductRepository repository) {
        if (repository.findByNameIgnoreCase(name).isPresent()) return;
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        repository.save(product);
    }
}
