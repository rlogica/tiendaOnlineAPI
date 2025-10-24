package com.delogica.proyecto.controller;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderItemRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Pruebas de integración para ProductController.
 * Utiliza Testcontainers con @ServiceConnection para una configuración automática.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Repositorios para preparar y verificar datos
    @Autowired
    private ProductRepository productRepository;
    // Otros repositorios necesarios para la limpieza completa
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;

    // --- Configuración de Testcontainers ---

    @Container
    @ServiceConnection
    private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>(DockerImageName.parse("mysql:8.0.33"));

    // --- Limpieza de la Base de Datos ---

    @BeforeEach
    void setUp() {
        // Limpiar en orden inverso de dependencia para asegurar que no haya FKs
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        addressRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();
    }

    // --- Pruebas para Product ---

    @Test
    @DisplayName("POST /products - Debería fallar validación con DTO vacío")
    void testCreateProduct_ValidationFails_OnEmptyDto() throws Exception {
        ProductCreateDto createDto = new ProductCreateDto(); // DTO vacío

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "name"), hasEntry("message", "El nombre no puede estar vacío")))))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "price"), hasEntry("message", "El precio no puede ser nulo")))))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "stock"), hasEntry("message", "El stock no puede ser nulo")))));
                // SKU es opcional, no debe fallar
    }

    @Test
    @DisplayName("POST /products - Debería crear producto exitosamente (con SKU generado)")
    void testCreateProduct_Success_WithGeneratedSku() throws Exception {
        ProductCreateDto createDto = ProductCreateDto.builder()
                .name("New Product")
                .description("Description")
                .price(new BigDecimal("19.99"))
                .stock(50)
                // No enviamos SKU
                .build();

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.sku").value(startsWith("P-"))) // Verificar formato del SKU generado
                .andExpect(jsonPath("$.name", is("New Product")))
                .andExpect(jsonPath("$.active", is(true))); // Debe crearse activo
    }

     @Test
    @DisplayName("POST /products - Debería crear producto exitosamente (con SKU proporcionado)")
    void testCreateProduct_Success_WithProvidedSku() throws Exception {
        ProductCreateDto createDto = ProductCreateDto.builder()
                .sku("CUSTOM-SKU-123") // SKU proporcionado
                .name("Another Product")
                .description("Another Desc")
                .price(new BigDecimal("25.50"))
                .stock(10)
                .build();

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.sku", is("CUSTOM-SKU-123"))) // Verificar que se usó el SKU proporcionado
                .andExpect(jsonPath("$.name", is("Another Product")));
    }

    @Test
    @DisplayName("POST /products - Debería fallar si SKU proporcionado ya existe")
    void testCreateProduct_Fails_OnDuplicateSku() throws Exception {
        // Arrange: Crear un producto existente
        productRepository.save(Product.builder().sku("EXISTING-SKU").name("Existing").price(BigDecimal.ONE).stock(1).active(true).build());

        // DTO con el mismo SKU
        ProductCreateDto createDto = ProductCreateDto.builder()
                .sku("EXISTING-SKU")
                .name("Duplicate Product")
                .price(new BigDecimal("9.99"))
                .stock(20)
                .build();

        // Act & Assert
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("BUSINESS_RULE_VIOLATION")))
                .andExpect(jsonPath("$.message", containsString("Ya existe un producto con el SKU: EXISTING-SKU")));
    }

    @Test
    @DisplayName("GET /products - Debería devolver lista paginada y filtrada")
    void testGetProducts_FilteredAndPaged() throws Exception {
        // Arrange: Crear productos
        productRepository.save(Product.builder().sku("A1").name("Apple iPhone").price(BigDecimal.TEN).stock(10).active(true).build());
        productRepository.save(Product.builder().sku("A2").name("Apple Watch").price(BigDecimal.ONE).stock(5).active(true).build());
        productRepository.save(Product.builder().sku("S1").name("Samsung Galaxy").price(BigDecimal.ZERO).stock(0).active(false).build()); // Inactivo

        // Act & Assert: Buscar productos activos con 'apple' en el nombre, paginado
        mockMvc.perform(get("/products")
                        .param("name", "apple") // Filtro nombre
                        .param("active", "true") // Filtro activo
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "name,desc")) // Ordenado descendente
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(2))) // iPhone y Watch
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("Apple Watch"))); // Watch va primero por orden descendente
    }

    @Test
    @DisplayName("GET /products/{id} - Debería devolver producto si existe")
    void testGetProductById_Found() throws Exception {
        Product product = productRepository.save(Product.builder().sku("GET1").name("Get Test").price(BigDecimal.ONE).stock(1).active(true).build());

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(product.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Get Test")));
    }

    @Test
    @DisplayName("GET /products/{id} - Debería devolver 404 si no existe")
    void testGetProductById_NotFound() throws Exception {
        mockMvc.perform(get("/products/{id}", 999L)) // ID inexistente
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("PUT /products/{id} - Debería actualizar producto exitosamente (parcial)")
    void testUpdateProduct_Success_Partial() throws Exception {
        // Arrange: Crear producto original
        Product product = productRepository.save(
                Product.builder()
                        .sku("UPD1")
                        .name("Original Name")
                        .description("Original Desc")
                        .price(new BigDecimal("10.00"))
                        .stock(100)
                        .active(true)
                        .build()
        );

        // DTO solo con los campos a cambiar
        ProductUpdateDto updateDto = ProductUpdateDto.builder()
                .name("Updated Name")
                .stock(90) // Cambia nombre y stock
                // price y description son null, active es null
                .build();

        // Act & Assert
        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(product.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Updated Name"))) // Actualizado
                .andExpect(jsonPath("$.description", is("Original Desc"))) // No debe cambiar
                .andExpect(jsonPath("$.price", is(10.00))) // No debe cambiar
                .andExpect(jsonPath("$.stock", is(90))) // Actualizado
                .andExpect(jsonPath("$.active", is(true))); // No debe cambiar

        // Verify en BD
        Optional<Product> updatedProduct = productRepository.findById(product.getId());
        assertThat(updatedProduct).isPresent();
        assertThat(updatedProduct.get().getName()).isEqualTo("Updated Name");
        assertThat(updatedProduct.get().getStock()).isEqualTo(90);
        assertThat(updatedProduct.get().getDescription()).isEqualTo("Original Desc");
        assertThat(updatedProduct.get().getPrice()).isEqualByComparingTo("10.00");
        assertThat(updatedProduct.get().isActive()).isTrue();
    }
     @Test
    @DisplayName("PUT /products/{id} - Debería reactivar un producto")
    void testUpdateProduct_Reactivate() throws Exception {
        // Arrange: Crear producto inactivo
        Product product = productRepository.save(
                Product.builder().sku("REAC").name("Inactive").price(BigDecimal.ONE).stock(10).active(false).build());

        // DTO para reactivar
        ProductUpdateDto updateDto = ProductUpdateDto.builder().active(true).build();

        // Act & Assert
        mockMvc.perform(put("/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(true))); // Debe estar activo

        // Verify en BD
        Optional<Product> updatedProduct = productRepository.findById(product.getId());
        assertThat(updatedProduct).isPresent();
        assertThat(updatedProduct.get().isActive()).isTrue();
    }


    @Test
    @DisplayName("DELETE /products/{id} - Debería realizar baja lógica (soft delete)")
    void testDeleteProduct_SoftDelete() throws Exception {
        // Arrange: Crear producto activo
        Product product = productRepository.save(
                Product.builder().sku("DEL1").name("To Delete").price(BigDecimal.ONE).stock(10).active(true).build());

        // Act & Assert
        mockMvc.perform(delete("/products/{id}", product.getId()))
                .andExpect(status().isNoContent()); // 204 No Content

        // Verify en BD
        Optional<Product> deletedProduct = productRepository.findById(product.getId());
        assertThat(deletedProduct).isPresent(); // El producto AÚN existe
        assertThat(deletedProduct.get().isActive()).isFalse(); // Pero está inactivo
    }
}
