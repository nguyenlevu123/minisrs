package com.re.minipj.service;

import com.re.minipj.dto.CartItem;
import com.re.minipj.model.Product;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    public static final String CART_SESSION_KEY = "cart";

    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public Map<Long, CartItem> getCart(HttpSession session) {
        Object value = session.getAttribute(CART_SESSION_KEY);
        if (value instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Long, CartItem> cart = (Map<Long, CartItem>) value;
            return cart;
        }
        Map<Long, CartItem> cart = new LinkedHashMap<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    public void addToCart(Long productId, int quantity, HttpSession session) {
        Product product = productService.findById(productId);
        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);
        if (item == null) {
            cart.put(productId, new CartItem(product, Math.max(quantity, 1)));
            return;
        }
        item.setQuantity(item.getQuantity() + Math.max(quantity, 1));
    }

    public void updateQuantity(Long productId, int quantity, HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        if (quantity <= 0) {
            cart.remove(productId);
            return;
        }
        CartItem item = cart.get(productId);
        if (item != null) {
            item.setQuantity(quantity);
        }
    }

    public BigDecimal getTotal(Map<Long, CartItem> cart) {
        return cart.values().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }
}
