package com.example.leminhhuy_j2ee_b5.controller;

import com.example.leminhhuy_j2ee_b5.model.Order;
import com.example.leminhhuy_j2ee_b5.service.OrderService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/order/{id}")
    public String orderDetail(@PathVariable String id, Model model, Principal principal) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "order/detail";
    }
}
