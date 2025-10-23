package com.delogica.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Order;

@Repository
// Extiende JpaSpecificationExecutor para permitir la construcción de consultas dinámicas.
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order>{
    // Comprueba si existen pedidos para un cliente específico
    boolean existsByCustomerId(Long customerId);
}
