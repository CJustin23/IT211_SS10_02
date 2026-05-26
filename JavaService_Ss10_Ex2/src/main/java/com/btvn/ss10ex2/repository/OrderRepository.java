package com.btvn.ss10ex2.repository;

import com.btvn.ss10ex2.model.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}