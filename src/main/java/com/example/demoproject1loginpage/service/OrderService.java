package com.example.demoproject1loginpage.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.demoproject1loginpage.domain.Cart;
import com.example.demoproject1loginpage.domain.CartItem;
import com.example.demoproject1loginpage.domain.CustomerOrder;
import com.example.demoproject1loginpage.domain.OrderItem;
import com.example.demoproject1loginpage.domain.User;
import com.example.demoproject1loginpage.dto.OrderResponse;
import com.example.demoproject1loginpage.repository.CartRepository;
import com.example.demoproject1loginpage.repository.OrderRepository;
import com.example.demoproject1loginpage.repository.ProductRepository;
import com.example.demoproject1loginpage.repository.UserRepository;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final CartRepository carts;
    private final CartService cartService;
    private final UserRepository users;
    private final ProductRepository products;
    public OrderService(OrderRepository orders, CartRepository carts, CartService cartService, UserRepository users, ProductRepository products) {
        this.orders = orders; this.carts = carts; this.cartService = cartService; this.users = users; this.products = products;
    }

    @Transactional
    public OrderResponse checkout(String username, String token) {
        User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        CustomerOrder previous = orders.findByUserIdAndCheckoutToken(user.getId(), token).orElse(null);
        if (previous != null) return new OrderResponse(previous);
        Cart cart = cartService.getCartForCheckout(username);
        if (cart.getItems().isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cart is empty");
        CustomerOrder order = new CustomerOrder(); order.setUser(user); order.setCheckoutToken(token);
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            if (cartItem.getQuantity() > cartItem.getProduct().getStock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
            OrderItem item = new OrderItem(); item.setOrder(order); item.setProductId(cartItem.getProduct().getId());
            item.setProductName(cartItem.getProduct().getName()); item.setUnitPrice(cartItem.getProduct().getPrice()); item.setQuantity(cartItem.getQuantity());
            order.getItems().add(item);
            cartItem.getProduct().setStock(cartItem.getProduct().getStock() - cartItem.getQuantity());
            cartItem.getProduct().setSalesCount(cartItem.getProduct().getSalesCount() + cartItem.getQuantity());
            products.save(cartItem.getProduct());
            total = total.add(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotal(total);
        CustomerOrder saved = orders.save(order);
        cart.getItems().clear(); carts.save(cart);
        return new OrderResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> history(String username) {
        User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return orders.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(OrderResponse::new).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse detail(String username, Long orderId) {
        User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        CustomerOrder order = orders.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new OrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> allOrders() {
        return orders.findAllByOrderByCreatedAtDesc().stream().map(OrderResponse::new).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal grossSales() {
        return orders.findAll().stream().map(CustomerOrder::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
