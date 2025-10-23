package com.delogica.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;

@Repository
// Extiende JpaSpecificationExecutor para permitir la construcción de consultas dinámicas.
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order>{

    // ?probar
    // Comprueba si existen pedidos para un cliente específico,
    // teniendo en cuenta ciertos estados de pedido.
    boolean existsByCustomerIdAndStatusIn(Long customerId, List<OrderStatus> statuses);

}
