package com.delogica.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{

    // ?probar
    // Comprueba de forma eficiente si existen pedidos para un cliente específico,
    // teniendo en cuenta ciertos estados de pedido.
    boolean existsByCustomerIdAndStatusIn(Long customerId, List<OrderStatus> statuses);
}
