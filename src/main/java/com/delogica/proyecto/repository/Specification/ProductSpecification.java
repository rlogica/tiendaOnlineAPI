package com.delogica.proyecto.repository.Specification;
import com.delogica.proyecto.domain.Product;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de utilidad para crear especificaciones de JPA para la entidad Product.
 * Permite construir consultas dinámicas basadas en los filtros proporcionados.
 */
@Component
public class ProductSpecification {

    /**
     * Crea una especificación de JPA a partir de criterios de búsqueda opcionales.
     * @param name Filtro opcional por nombre (búsqueda parcial, no sensible a mayúsculas).
     * @param active Filtro opcional por estado activo.
     * @return un objeto Specification que puede ser usado por el repositorio.
     */
    public Specification<Product> findByCriteria(String name, Boolean active) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Añadir predicado para el filtro 'name' si se proporciona
            if (StringUtils.hasText(name)) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            // Añadir predicado para el filtro 'active' si se proporciona
            if (active != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), active));
            }

            // Combina todos los predicados con un AND lógico
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}