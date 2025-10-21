package com.delogica.proyecto.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Product;

@Repository
// JpaSpecificationExecutor para permitir la construcción de consultas dinámicas.
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    // Comprueba si ya existe un producto con el SKU dado, ignorando mayúsculas y minúsculas
    boolean existsBySkuIgnoreCase(String sku);
    
    // Busca el ID más alto en la tabla de productos.
    @Query("SELECT MAX(p.id) FROM Product p")
    Optional<Long> findMaxId();

    List<Product> findAllById(Iterable<Long> ids);
}
