package com.example.leminhhuy_j2ee_b5.repository;

import com.example.leminhhuy_j2ee_b5.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {
}

