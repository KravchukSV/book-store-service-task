package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByClientEmail(String email, Pageable pageable);

    Page<Order> findByEmployeeEmail(String email, Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    Page<Order> findByStatusAndClientEmail(OrderStatus status, Pageable pageable,  String clientEmail);

    Page<Order> findByStatusAndEmployeeEmail(OrderStatus status, Pageable pageable,  String employeeEmail);

    boolean existsByClientEmailAndStatusIn(String email, List<OrderStatus> statuses);
     List<Order> findAllByClientEmail(String email);
}