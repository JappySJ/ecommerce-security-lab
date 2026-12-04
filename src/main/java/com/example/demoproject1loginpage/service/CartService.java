package com.example.demoproject1loginpage.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.demoproject1loginpage.domain.Cart;
import com.example.demoproject1loginpage.domain.CartItem;
import com.example.demoproject1loginpage.domain.Product;
import com.example.demoproject1loginpage.domain.User;
import com.example.demoproject1loginpage.dto.CartResponse;
import com.example.demoproject1loginpage.dto.CartResponse.CartLine;
import com.example.demoproject1loginpage.repository.CartRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;
import com.example.demoproject1loginpage.repository.UserRepository;

@Service
public class CartService {
    private final CartRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    public CartService(CartRepository carts, ProductRepository products, UserRepository users) {
        this.carts = carts; this.products = products; this.users = users;
    }

    @Transactional(readOnly = true)
    public CartResponse get(String username) { return response(findCart(username)); }

    @Transactional
    public CartResponse add(String username, Long productId, int quantity) {
        Cart cart = findOrCreate(username);
        Product product = products.findById(productId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        if (quantity > product.getStock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        CartItem item = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(productId)).findFirst().orElse(null);
        int updated = quantity + (item == null ? 0 : item.getQuantity());
        if (updated > product.getStock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        if (item == null) { item = new CartItem(); item.setCart(cart); item.setProduct(product); cart.getItems().add(item); }
        item.setQuantity(updated);
        return response(carts.save(cart));
    }

    @Transactional
    public CartResponse update(String username, Long productId, int quantity) {
        Cart cart = findCart(username);
        CartItem item = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(productId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        if (quantity > item.getProduct().getStock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        item.setQuantity(quantity);
        return response(carts.save(cart));
    }

    @Transactional
    public CartResponse remove(String username, Long productId) {
        Cart cart = findCart(username);
        boolean removed = cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));
        if (!removed) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        return response(carts.save(cart));
    }

    @Transactional
    public Cart getCartForCheckout(String username) { return findCart(username); }

    private Cart findCart(String username) {
        User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return carts.findByUserId(user.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart is empty"));
    }
    private Cart findOrCreate(String username) {
        User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return carts.findByUserId(user.getId()).orElseGet(() -> { Cart c = new Cart(); c.setUser(user); return carts.save(c); });
    }
    private CartResponse response(Cart cart) {
        List<CartLine> lines = new ArrayList<>(); BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            CartLine line = new CartLine(item.getProduct().getId(), item.getProduct().getName(), item.getProduct().getPrice(), item.getQuantity());
            lines.add(line); total = total.add(line.getSubtotal());
        }
        return new CartResponse(lines, total);
    }
}
