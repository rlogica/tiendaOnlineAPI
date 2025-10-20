package com.delogica.proyecto.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.repository.ProductRepository;
import com.delogica.proyecto.repository.Specification.ProductSpecification;


@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductSpecification productSpecification;

    public ProductService(ProductRepository productRepository, ProductSpecification productSpecification) {
        this.productRepository = productRepository;
        this.productSpecification = productSpecification;
    }

    // Obtener todos los productos, de forma paginada y filtrada
    @Transactional(readOnly = true)
    public Page<Product> getAllProducts(String name, Boolean active, Pageable pageable) {
        Specification<Product> spec = productSpecification.findByCriteria(name, active);
        return productRepository.findAll(spec, pageable);
    }
}
