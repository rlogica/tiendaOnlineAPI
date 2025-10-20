package com.delogica.proyecto.repository.Specification;

import com.delogica.proyecto.domain.Customer;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase que construye una Specification de JPA para filtrar clientes dinámicamente.
 */
@Component
public class CustomerSpecification {

    public Specification<Customer> findByCriteria(String email) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Si el parámetro 'email' tiene texto, añadimos un filtro 'LIKE'
            if (StringUtils.hasText(email)) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("email")),
                    "%" + email.toLowerCase() + "%"
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
