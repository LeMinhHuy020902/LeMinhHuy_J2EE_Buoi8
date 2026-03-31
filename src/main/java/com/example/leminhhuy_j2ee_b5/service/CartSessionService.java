package com.example.leminhhuy_j2ee_b5.service;

import com.example.leminhhuy_j2ee_b5.model.Cart;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class CartSessionService {

    public static final String SESSION_CART_KEY = "SHOPPING_CART";

    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    public void saveCart(HttpSession session, Cart cart) {
        session.setAttribute(SESSION_CART_KEY, cart);
    }
}
