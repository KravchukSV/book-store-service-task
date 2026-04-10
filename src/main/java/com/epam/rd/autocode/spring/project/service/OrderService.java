package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

public interface OrderService {

    Page<OrderDTO> getOrdersByClient(String clientEmail, Pageable pageable, OrderStatus status);

    Page<OrderDTO> getOrdersByEmployee(String employeeEmail, Pageable pageable, OrderStatus status);

    OrderDTO addOrder(OrderDTO order);

    void processCheckout(String clientEmail);

    Page<OrderDTO> getAllOrders(Pageable pageable,  OrderStatus status);

    void assignOrderToEmployee(Long id, String employeeEmail);

    void cancelOrder(String name, Long id);

    void performOrder(String name, Long orderId);
}
