package org.example.daos;

import org.example.model.Order;
import org.example.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderDao {
    long create(Order order);
    Optional<Order> findById(long id);
    List<Order> findAll();
    List<Order> findByStatus(OrderStatus status); // фильтр по статусу
    boolean updateStatus(long id, OrderStatus status);
    boolean delete(long id);
}