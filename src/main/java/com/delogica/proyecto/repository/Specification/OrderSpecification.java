package com.delogica.proyecto.repository.Specification;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que construye una Specification de JPA para filtrar pedidos dinámicamente.
 */
@Component
public class OrderSpecification {

    public Specification<Order> findByCriteria(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Filtro por ID de cliente
            if (customerId != null) {
                // Se necesita un JOIN para acceder a la tabla de clientes
                Join<Order, Customer> customerJoin = root.join("customer");
                predicates.add(criteriaBuilder.equal(customerJoin.get("id"), customerId));
            }

            // 2. Filtro por fecha de inicio (desde)
            if (fromDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("orderDate"), fromDate));
            }

            // 3. Filtro por fecha de fin (hasta)
            if (toDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("orderDate"), toDate));
            }

            // 4. Filtro por estado del pedido
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Se combinan todos los filtros con un 'AND'
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
