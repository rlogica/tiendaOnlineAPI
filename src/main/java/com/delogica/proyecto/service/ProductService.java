package com.delogica.proyecto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductSpecification productSpecification;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, 
            ProductSpecification productSpecification, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productSpecification = productSpecification;
        this.productMapper = productMapper;
    }

    // Obtener una lista paginada y filtrada de productos.
    @Transactional(readOnly = true)
    public Page<Product> findAll(String name, Boolean active, Pageable pageable) {
        log.info("E");
        log.debug("Buscando productos con filtros - Nombre: '{}', Activo: {}, Paginación: {}", name, active, pageable);
        Specification<Product> spec = productSpecification.findByCriteria(name, active);
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        
        return productPage;
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        log.debug("Buscando producto con ID: {}", id);
        // findById devuelve un Optional<Product>
        // Si no lo encuentra, orElseThrow lanza la excepción indicada
        return productRepository.findById(id).map(product -> {
                    log.info("Producto encontrado con ID: {}", id);
                    return product;
                })
                .orElseThrow(() -> {
                    log.warn("Producto no encontrado con ID: {}", id);
                    return new ResourceNotFoundException("Producto no encontrado con id: " + id);
                });
    }

    // Obtener todos los productos por una lista de IDs
    @Transactional(readOnly = true)
    public List<Product> findAllById(List<Long> ids) {
        log.debug("Buscando productos por lista de IDs: {}", ids);
        List<Product> products = productRepository.findAllById(ids);
        log.info("Encontrados {} productos de {} IDs solicitados", products.size(), ids.size());
        return products;
    }

    @Transactional
    public Product createProduct(Product product) {
        log.info("Iniciando creación de producto con nombre: '{}', SKU proporcionado: '{}'", product.getName(), product.getSku());
       // Gestionar y validar el SKU
       String sku;
        if (StringUtils.hasText(product.getSku())) {
            sku = product.getSku().toUpperCase(); // Normalizar a mayúsculas
            log.debug("SKU proporcionado: {}. Validando unicidad...", sku);
            if (productRepository.existsBySkuIgnoreCase(sku)) {
                log.warn("Intento de crear producto con SKU duplicado: {}", sku);
                throw new BusinessRuleException("Ya existe un producto con el SKU: " + product.getSku());
            }
        } else {
            // Si el usuario no envía un SKU, se genera uno automáticamente
            sku = generateNextSku();
            log.debug("No se proporcionó SKU. Generado automáticamente: {}", sku);
            product.setSku(sku);
        }

        // Regla de negocio: un nuevo producto siempre se crea como activo
        product.setActive(true);
         log.debug("Estableciendo producto como activo.");

        Product savedProduct = productRepository.save(product);
        log.info("Producto ID: {} creado exitosamente con SKU: {}", savedProduct.getId(), savedProduct.getSku());
        return savedProduct;
    }

    @Transactional
    public Product updateProduct(Long productId, Product product) {
        log.info("Iniciando actualización del producto ID: {}", productId);
        // Buscar si existe el producto y obtenerlo
        Product existingProduct = findById(productId);
        log.debug("Producto existente encontrado: {}", existingProduct);

        // Verificar el campo active si se proporciona
        if (product.isActive() == false) {
            product.setActive(existingProduct.isActive());
        }

         // Actualizar solo los campos proporcionados (no nulos)
        productMapper.updateProductFromEntity(product, existingProduct);
        log.debug("Cambios aplicados a la entidad en memoria.");

        // Guardar la entidad 
        Product updatedProduct = productRepository.save(existingProduct);
        log.info("Producto ID: {} actualizado exitosamente.", updatedProduct.getId());
        return updatedProduct;
    }

    @Transactional
    public void desactivate(Long productId) {
        log.info("Iniciando baja lógica del producto ID: {}", productId);
        // Obtener el producto a desactivar
        Product product = findById(productId);
        // Lógica de baja: Actualizar estado a inactivo
        product.setActive(false);
        log.debug("Marcando producto ID: {} como inactivo.", productId);

        productRepository.save(product);
        log.info("Producto ID: {} marcado como inactivo (baja lógica) exitosamente.", productId);
    }

    
    /**
     * Genera el siguiente SKU disponible basándose en el ID más alto de la tabla.
     * La lógica sigue el patrón P-100, P-101, etc.
     * @return El nuevo SKU generado.
     */
    private String generateNextSku() {
        // Busca el ID más alto. Si la tabla está vacía, devuelve 0.
        long maxId = productRepository.findMaxId().orElse(0L);
        log.debug("ID máximo encontrado en productos: {}", maxId);
        // El siguiente ID será el máximo actual + 1.
        long nextId = maxId + 1;
        // Se genera el SKU con el formato P-(ID + 99) para obtener P-100, P-101...
        String newSku = "P-" + (nextId + 99);
        log.debug("Generado SKU: {}", newSku);
        return newSku;
    }
}