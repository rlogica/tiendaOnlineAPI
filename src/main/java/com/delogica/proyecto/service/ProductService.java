package com.delogica.proyecto.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.mapper.ProductMapper;
import com.delogica.proyecto.repository.ProductRepository;
import com.delogica.proyecto.repository.Specification.ProductSpecification;

import org.springframework.util.StringUtils;
import java.util.List;


@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductSpecification productSpecification;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, 
            ProductSpecification productSpecification, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productSpecification = productSpecification;
        this.productMapper = productMapper;
    }

    // Obtener todos los productos, de forma paginada y filtrada
    @Transactional(readOnly = true)
    public Page<Product> findAll(String name, Boolean active, Pageable pageable) {
        Specification<Product> spec = productSpecification.findByCriteria(name, active);
        return productRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        // findById devuelve un Optional<Product>
        // Si no lo encuentra, orElseThrow lanza la excepción indicada
        return productRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("Producto no encontrado con id: " + id)
        );
    }

    // Obtener todos los productos por una lista de IDs
    @Transactional(readOnly = true)
    public List<Product> findAllById(List<Long> ids) {
        return productRepository.findAllById(ids);
    }

    @Transactional
    public Product createProduct(Product product) {
       // Gestionar y validar el SKU
        if (StringUtils.hasText(product.getSku())) {
            // Si el usuario envía un SKU, validar que no esté en uso
            if (productRepository.existsBySkuIgnoreCase(product.getSku())) {
                throw new BusinessRuleException("Ya existe un producto con el SKU: " + product.getSku());
            }
        } else {
            // Si el usuario no envía un SKU, se genera uno automáticamente
            product.setSku(generateNextSku());
        }

        // Regla de negocio: un nuevo producto siempre se crea como activo
        product.setActive(true);
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long productId, Product product) {
        // Buscar si existe el producto y obtenerlo
        Product existingProduct = findById(productId);

        // Verificar el campo active si se proporciona
        if (product.isActive() == false) {
            product.setActive(existingProduct.isActive());
        }

         // Actualizar solo los campos proporcionados (no nulos)
        productMapper.updateProductFromEntity(product, existingProduct);

        // Guardar la entidad (responsabilidad del servicio)
        return productRepository.save(existingProduct);
    }

    @Transactional
    public void desactivate(Long productId) {
        // Obtener el producto a desactivar
        Product product = findById(productId);
        // Lógica de baja: Actualizar estado a inactivo
        product.setActive(false);
        
        productRepository.save(product);
    }

    
    /**
     * Genera el siguiente SKU disponible basándose en el ID más alto de la tabla.
     * La lógica sigue el patrón P-100, P-101, etc.
     * @return El nuevo SKU generado.
     */
    private String generateNextSku() {
        // Busca el ID más alto. Si la tabla está vacía, devuelve 0.
        long maxId = productRepository.findMaxId().orElse(0L);
        // El siguiente ID será el máximo actual + 1.
        long nextId = maxId + 1;
        // Se genera el SKU con el formato P-(ID + 99) para obtener P-100, P-101...
        return "P-" + (nextId + 99);
    }
}