package com.delogica.proyecto.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long>{

    /**
     * Busca clientes cuyo email contenga el string proporcionado (ignorando mayúsculas/minúsculas)
     * y devuelve los resultados de forma paginada.
     */
    Page<Customer> findByEmailContainingIgnoreCase(String email, Pageable pageable); // convención de nombres
    
    boolean existsByEmail(String email);
}
