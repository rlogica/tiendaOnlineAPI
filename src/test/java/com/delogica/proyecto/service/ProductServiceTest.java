package com.delogica.proyecto.service;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.mapper.ProductMapper;
import com.delogica.proyecto.repository.ProductRepository;
import com.delogica.proyecto.repository.Specification.ProductSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para ProductService.
 * Aislamos el servicio y "mockeamos" todas sus dependencias.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    // Mocks: Dependencias que serán simuladas
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductSpecification productSpecification;
    @Mock
    private ProductMapper productMapper;

    // Instancia bajo prueba: se le inyectarán los mocks
    @InjectMocks
    private ProductService productService;
    
    @Test
    @DisplayName("Debería encontrar y devolver una página de productos")
    void findAll_Success() {
        // --- 1. Arrange ---
        Pageable pageable = Pageable.unpaged();
        Product product = new Product();
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);
        
        // Simular que la especificación devuelve un objeto Specification (no nulo)
        when(productSpecification.findByCriteria(any(), any())).thenReturn(Specification.where(null));
        // Simular que el repositorio devuelve una página
        when(productRepository.findAll(ArgumentMatchers.<Specification<Product>>any(), any(Pageable.class)))
            .thenReturn(productPage);
        // --- 2. Act ---
        Page<Product> result = productService.findAll("Café", true, pageable);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        // Verificar que se llamó a la especificación y al repositorio
        verify(productSpecification, times(1)).findByCriteria("Café", true);
        verify(productRepository, times(1)).findAll(ArgumentMatchers.<Specification<Product>>any(), eq(pageable));
    }
    
    @Test
    @DisplayName("Debería lanzar ResourceNotFoundException si findById no encuentra nada")
    void findById_ShouldThrowException_WhenNotFound() {
            // --- 1. Arrange ---
            // Simular que el repositorio devuelve un Optional vacío
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        
        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> productService.findById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Producto no encontrado con id: 99");
    }

    @Test
    @DisplayName("Debería crear un producto exitosamente con SKU proporcionado")
    void createProduct_Success_WithSkuProvided() {
        // --- 1. Arrange ---
        Product productToCreate = new Product();
        productToCreate.setSku("P-123");
        productToCreate.setName("Test Product");
        productToCreate.setPrice(BigDecimal.TEN);

        // Simular que el SKU no existe
        when(productRepository.existsBySkuIgnoreCase("P-123")).thenReturn(false);
        // Simular el guardado
        when(productRepository.save(any(Product.class))).thenReturn(productToCreate);

        // --- 2. Act ---
        Product result = productService.createProduct(productToCreate);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        assertThat(result.getSku()).isEqualTo("P-123");
        assertThat(result.isActive()).isTrue(); // Verifica que se setea como activo
        verify(productRepository, times(1)).save(productToCreate);
    }

    @Test
    @DisplayName("Debería crear un producto exitosamente y generar SKU")
    void createProduct_Success_WithSkuGenerated() {
        // --- 1. Arrange ---
        Product productToCreate = new Product(); // SKU es null
        productToCreate.setName("Test Product");
        productToCreate.setPrice(BigDecimal.TEN);

        // Simular que no existe (la comprobación de "hasText" será false)
        // Simular la generación de SKU
        when(productRepository.findMaxId()).thenReturn(Optional.of(50L));
        // Simular el guardado
        when(productRepository.save(any(Product.class))).thenReturn(productToCreate);

        // --- 2. Act ---
        Product result = productService.createProduct(productToCreate);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        assertThat(result.getSku()).isEqualTo("P-150"); // 99 + 50 + 1
        assertThat(result.isActive()).isTrue();
        verify(productRepository, times(1)).save(productToCreate);
    }
    
    @Test
    @DisplayName("Debería lanzar BusinessRuleException si el SKU proporcionado ya existe")
    void createProduct_ShouldThrowException_WhenSkuExists() {
        // --- 1. Arrange ---
        Product productToCreate = new Product();
        productToCreate.setSku("P-123"); // SKU proporcionado
        
        // Simular que el SKU SÍ existe
        when(productRepository.existsBySkuIgnoreCase("P-123")).thenReturn(true);

        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> productService.createProduct(productToCreate))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Ya existe un producto con el SKU: P-123");
            
        // Verificar que NUNCA se intentó guardar
        verify(productRepository, never()).save(any(Product.class));
    }
    
    @Test
    @DisplayName("Debería actualizar un producto exitosamente")
    void updateProduct_Success() {
        // --- 1. Arrange ---
        Product existingProduct = new Product(); // El producto real de la DB
        existingProduct.setId(1L);
        existingProduct.setName("Producto Viejo");

        Product productWithUpdates = new Product(); // El objeto "hueco"
        productWithUpdates.setName("Producto Nuevo");
        
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

        // --- 2. Act ---
        Product result = productService.updateProduct(1L, productWithUpdates);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        // Verificar que se llamó al mapper para fusionar los objetos
        verify(productMapper, times(1)).updateProductFromEntity(productWithUpdates, existingProduct);
        // Verificar que se guardó
        verify(productRepository, times(1)).save(existingProduct);
    }
    
    @Test
    @DisplayName("Debería realizar una baja lógica (soft delete) exitosamente")
    void softDeleteProduct_Success() {
        // --- 1. Arrange ---
        Product product = new Product();
        product.setId(1L);
        product.setActive(true); // Estado inicial
        
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // --- 2. Act ---
        productService.desactivate(1L);

        // --- 3. Assert ---
        // Verificar que el estado del objeto cambió a inactivo
        assertThat(product.isActive()).isFalse();
        // Verificar que se llamó a save para persistir este cambio
        verify(productRepository, times(1)).save(product);
    }
}