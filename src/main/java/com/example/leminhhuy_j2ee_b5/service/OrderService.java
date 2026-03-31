package com.example.leminhhuy_j2ee_b5.service;

import com.example.leminhhuy_j2ee_b5.model.Cart;
import com.example.leminhhuy_j2ee_b5.model.CartLine;
import com.example.leminhhuy_j2ee_b5.model.Order;
import com.example.leminhhuy_j2ee_b5.model.OrderDetail;
import com.example.leminhhuy_j2ee_b5.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order checkout(String username, Cart cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng trống, không thể đặt hàng.");
        }

        List<OrderDetail> details = new ArrayList<>();
        for (CartLine line : cart.getLines()) {
            OrderDetail detail = new OrderDetail(
                    line.getProductId(),
                    line.getProductName(),
                    line.getUnitPrice(),
                    line.getQuantity(),
                    line.getLineTotal()
            );
            details.add(detail);
        }

        Order order = new Order();
        order.setUsername(username);
        order.setCreatedAt(LocalDateTime.now());
        order.setDetails(details);
        order.setTotalAmount(cart.getGrandTotal());
        return orderRepository.save(order);
    }

    public Order findById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng: " + id));
    }
}

