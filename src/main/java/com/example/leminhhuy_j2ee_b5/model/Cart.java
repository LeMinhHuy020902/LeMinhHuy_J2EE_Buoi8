package com.example.leminhhuy_j2ee_b5.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Cart implements Serializable {

    private final List<CartLine> lines = new ArrayList<>();

    public List<CartLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public void addOrMergeLine(String productId, String productName, BigDecimal unitPrice,
                               int requestQuantity, int maxStockInStore) {
        if (requestQuantity < 1 || maxStockInStore < 1) {
            return;
        }
        int allowed = Math.min(requestQuantity, maxStockInStore);
        for (CartLine line : lines) {
            if (line.getProductId().equals(productId)) {
                int merged = Math.min(line.getQuantity() + requestQuantity, maxStockInStore);
                line.setQuantity(merged);
                return;
            }
        }
        lines.add(new CartLine(productId, productName, unitPrice, allowed));
    }

    public void updateLineQuantity(String productId, int newQuantity, int maxStockInStore) {
        if (newQuantity < 1) {
            removeLine(productId);
            return;
        }
        int q = Math.min(newQuantity, maxStockInStore);
        for (CartLine line : lines) {
            if (line.getProductId().equals(productId)) {
                line.setQuantity(q);
                return;
            }
        }
    }

    public void removeLine(String productId) {
        lines.removeIf(l -> l.getProductId().equals(productId));
    }

    public Optional<CartLine> findLine(String productId) {
        return lines.stream().filter(l -> l.getProductId().equals(productId)).findFirst();
    }

    public BigDecimal getGrandTotal() {
        return lines.stream()
                .map(CartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
