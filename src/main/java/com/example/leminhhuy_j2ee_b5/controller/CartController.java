package com.example.leminhhuy_j2ee_b5.controller;

import com.example.leminhhuy_j2ee_b5.model.Cart;
import com.example.leminhhuy_j2ee_b5.model.Order;
import com.example.leminhhuy_j2ee_b5.model.Product;
import com.example.leminhhuy_j2ee_b5.service.CartSessionService;
import com.example.leminhhuy_j2ee_b5.service.OrderService;
import com.example.leminhhuy_j2ee_b5.service.ProductService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartSessionService cartSessionService;
    private final ProductService productService;
    private final OrderService orderService;

    public CartController(CartSessionService cartSessionService,
                          ProductService productService,
                          OrderService orderService) {
        this.cartSessionService = cartSessionService;
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model, Principal principal) {
        Cart cart = cartSessionService.getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "cart/view";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam String productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        Product product = productService.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + productId));
        int q = quantity < 1 ? 1 : quantity;
        Cart cart = cartSessionService.getCart(session);
        cart.addOrMergeLine(
                product.getId(),
                product.getName(),
                product.getPrice(),
                q,
                product.getQuantity()
        );
        cartSessionService.saveCart(session, cart);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateLine(@RequestParam String productId,
                             @RequestParam int quantity,
                             HttpSession session) {
        Product product = productService.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm: " + productId));
        Cart cart = cartSessionService.getCart(session);
        cart.updateLineQuantity(productId, quantity, product.getQuantity());
        cartSessionService.saveCart(session, cart);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeLine(@PathVariable String productId, HttpSession session) {
        Cart cart = cartSessionService.getCart(session);
        cart.removeLine(productId);
        cartSessionService.saveCart(session, cart);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session, Principal principal) {
        Cart cart = cartSessionService.getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        String username = principal != null ? principal.getName() : "anonymous";
        Order order = orderService.checkout(username, cart);
        cartSessionService.saveCart(session, new Cart());
        return "redirect:/order/" + order.getId();
    }
}
