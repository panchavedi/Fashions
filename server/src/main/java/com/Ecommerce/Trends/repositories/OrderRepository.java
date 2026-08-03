package com.Ecommerce.Trends.repositories;

import com.Ecommerce.Trends.auth.entities.User;
import com.Ecommerce.Trends.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByUser(User user);
}
