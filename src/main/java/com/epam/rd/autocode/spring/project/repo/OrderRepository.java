package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByClientId(Long clientId, Pageable pageable);

    Page<Order> findByEmployeeId(Long employeeId, Pageable pageable);

    void deleteAllByClientId(Long clientId);

    Page<Order> findAllByOrderStatusAndEmployeeIsNull(OrderStatus status, Pageable pageable);
}
