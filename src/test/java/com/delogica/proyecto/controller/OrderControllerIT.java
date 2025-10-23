package com.delogica.proyecto.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.Order.OrderStatusUpdateDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderItemRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Pruebas de integración para OrderController.
 * Utiliza Testcontainers para levantar una BD MySQL real y aislada.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Repositorios para preparar los datos de prueba
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository; // Asumiendo que existe para limpiar

    // --- Configuración de Testcontainers ---

    /** 
        @Container: Esta anotación es para JUnit 5. Le dice a JUnit: 
     * "Oye, soy un contenedor de Testcontainers. Eres responsable de mi ciclo de vida. 
     * Tienes que arrancarme antes de que empiecen los tests y detenerme cuando terminen". 
     * 
     * @ServiceConnection: Esta anotación es para Spring Boot. Le dice a Spring: 
     * "Oye, JUnit va a arrancar este contenedor. Quiero que, automáticamente, te conectes a él. 
     * Obtén su URL, su nombre de usuario y su contraseña (los que sean, da igual, son dinámicos) 
     * y úsalos para configurar el DataSource principal de la aplicación. No me preguntes más".
    */
    @Container
    @ServiceConnection
    private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>(DockerImageName.parse("mysql:8.0.33"));

    // --- Limpieza de la Base de Datos ---

    @BeforeEach
    void setUp() {
        // Limpiar en orden inverso de dependencia para evitar errores de FK
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        addressRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();
    }

    // --- Pruebas ---

    @Test
    @DisplayName("Debería fallar la validación al crear pedido con DTO vacío")
    void testCreateOrder_ValidationFails_OnEmptyDto() throws Exception {
        OrderCreateDto createDto = new OrderCreateDto(); // DTO vacío

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))   
                 // Verificar que el array "details" contenga un objeto
                // que cumpla AMBAS condiciones (field y message).
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "customerId"),
                                hasEntry("message", "El ID del cliente no puede ser nulo")
                        )
                )))
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "shippingAddressId"),
                                hasEntry("message", "El ID de la dirección de envío no puede ser nulo")
                        )
                )))
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "items"),
                                hasEntry("message", "El pedido debe contener al menos un artículo")
                        )
                )));
    }

    @Test
    @DisplayName("Debería crear un pedido exitosamente y calcular totales")
    void testCreateOrder_Success_AndCalculatesTotal() throws Exception {
         // 1. Arrange: Crear datos base usando el patrón Builder
        Customer customer = customerRepository.save(
                Customer.builder()
                        .fullName("Test Customer")
                        .email("test@customer.com")
                        .phone("123")
                        .build()
        );
        Address address = addressRepository.save(
                Address.builder()
                        .customer(customer)
                        .line1("Street 123")
                        .city("City")
                        .postalCode("12345")
                        .country("Country")
                        .isDefault(true)
                        .build()
        );
        Product product = productRepository.save(
                Product.builder()
                        .sku("P-101")
                        .name("Test Product")
                        .description("Desc")
                        .price(new BigDecimal("10.00"))
                        .stock(100)
                        .active(true)
                        .build()
        );

        OrderItemCreateDto itemDto = new OrderItemCreateDto();
        itemDto.setProductId(product.getId());
        itemDto.setQuantity(2); // Cantidad: 2

        OrderCreateDto createDto = new OrderCreateDto();
        createDto.setCustomerId(customer.getId());
        createDto.setShippingAddressId(address.getId());
        createDto.setItems(List.of(itemDto));

        // 2. Act
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                // 3. Assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.total", is(20.00))) // 10.00 * 2
                .andExpect(jsonPath("$.items[0].quantity", is(2)))
                .andExpect(jsonPath("$.items[0].unitPrice", is(10.00)))
                .andExpect(jsonPath("$.items[0].lineTotal", is(20.00))); // 10.00 * 2

        // 4. Verify (Verificar efecto secundario: stock actualizado)
        Optional<Product> updatedProduct = productRepository.findById(product.getId());
        assertThat(updatedProduct).isPresent();
        assertThat(updatedProduct.get().getStock()).isEqualTo(98); // 100 - 2
    }

    @Test
    @DisplayName("Debería fallar al crear pedido con stock insuficiente")
    void testCreateOrder_Fails_OnInsufficientStock() throws Exception {
        // 1. Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("test@customer.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Street 123").city("City").postalCode("12345").country("Country").isDefault(true).build());
        Product product = productRepository.save(Product.builder().sku("P-101").name("Low Stock").price(new BigDecimal("10.00")).stock(5).active(true).build()); // Stock: 5
        
        OrderItemCreateDto itemDto = new OrderItemCreateDto();
        itemDto.setProductId(product.getId());
        itemDto.setQuantity(10); // Pide 10

        OrderCreateDto createDto = new OrderCreateDto();
        createDto.setCustomerId(customer.getId());
        createDto.setShippingAddressId(address.getId());
        createDto.setItems(List.of(itemDto));

        // 2. Act & 3. Assert
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isConflict()) // 409 Conflict
                .andExpect(jsonPath("$.code", is("BUSINESS_RULE_VIOLATION")))
                .andExpect(jsonPath("$.message", containsString("Stock insuficiente")));
    }

     @Test
    @DisplayName("Debería fallar al crear pedido con un producto inactivo")
    void testCreateOrder_Fails_OnInactiveProduct() throws Exception {
        // 1. Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("test@customer.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Street 123").city("City").postalCode("12345").country("Country").isDefault(true).build());
        // Crear un producto INACTIVO
        Product inactiveProduct = productRepository.save(Product.builder().sku("P-INACTIVE").name("Inactive Product").price(new BigDecimal("5.00")).stock(100).active(false).build()); // active = false

        OrderItemCreateDto itemDto = new OrderItemCreateDto();
        itemDto.setProductId(inactiveProduct.getId());
        itemDto.setQuantity(1); // Pide 1 (hay stock, pero está inactivo)

        OrderCreateDto createDto = new OrderCreateDto();
        createDto.setCustomerId(customer.getId());
        createDto.setShippingAddressId(address.getId());
        createDto.setItems(List.of(itemDto));

        // 2. Act & 3. Assert
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isConflict()) // 409 Conflict
                .andExpect(jsonPath("$.code", is("BUSINESS_RULE_VIOLATION")))
                .andExpect(jsonPath("$.message", containsString("no está activo y no se puede comprar"))); // Mensaje específico del OrderService
    }

    @Test
    @DisplayName("Debería fallar al cambiar estado con una transición inválida")
    void testUpdateOrderStatus_Fails_OnInvalidTransition() throws Exception {
        // 1. Arrange: Crear un pedido que ya está ENVIADO
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("test@customer.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Street 123").city("City").postalCode("12345").country("Country").isDefault(true).build());
        Order order = Order.builder()
                .customer(customer)
                .shippingAddress(address)
                .orderDate(LocalDateTime.now()) 
                .status(OrderStatus.SHIPPED)
                .total(BigDecimal.TEN)
                .build();
        order = orderRepository.save(order);

        OrderStatusUpdateDto updateDto = new OrderStatusUpdateDto();
        updateDto.setNewStatus(OrderStatus.PAID); // Intentar volver a PAID (inválido)

        // 2. Act & 3. Assert
        mockMvc.perform(put("/api/orders/{id}/status", order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("BUSINESS_RULE_VIOLATION")))
                .andExpect(jsonPath("$.message", containsString("No se puede cambiar el estado de un pedido que ya está SHIPPED")));
    }
    
    @Test
    @DisplayName("Debería cancelar pedido y restaurar stock")
    void testUpdateOrderStatus_Success_AndRestoresStock_OnCancel() throws Exception {
        // 1. Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("test@customer.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Street 123").city("City").postalCode("12345").country("Country").isDefault(true).build());
        Product product = productRepository.save(Product.builder().sku("P-101").name("Test Product").price(new BigDecimal("10.00")).stock(90).active(true).build()); // Stock inicial 90
        Order order = Order.builder()
                .customer(customer)
                .shippingAddress(address)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PAID) // Estado PAID
                .total(new BigDecimal("100.00"))
                .build();
        OrderItem item = OrderItem.builder()
                .order(order) // Relación Item -> Order
                .product(product)
                .quantity(10) // Se compraron 10
                .unitPrice(new BigDecimal("10.00"))
                .build(); 
        // Establecer la relación Order -> Item
        order.getItems().add(item); 
        
        // Guardar el Order. CascadeType.ALL guardará el OrderItem también.
        orderRepository.save(order);

        OrderStatusUpdateDto updateDto = new OrderStatusUpdateDto();
        updateDto.setNewStatus(OrderStatus.CANCELLED); // Cancelar el pedido

        // 2. Act
        mockMvc.perform(put("/api/orders/{id}/status", order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                // 3. Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));

        // 4. Verify: El stock debe haber vuelto a 100 (90 + 10)
        Optional<Product> updatedProduct = productRepository.findById(product.getId());
        assertThat(updatedProduct).isPresent();
        assertThat(updatedProduct.get().getStock()).isEqualTo(100);
    }

    @Test
    @DisplayName("Debería listar pedidos filtrados por cliente y estado")
    void testGetOrders_WithFilters_Success() throws Exception {
        // 1. Arrange: Crear datos de prueba
        Customer customer1 = customerRepository.save(Customer.builder().fullName("Customer 1").email("c1@c.com").build());
        Customer customer2 = customerRepository.save(Customer.builder().fullName("Customer 2").email("c2@c.com").build());
        Address address1 = addressRepository.save(Address.builder().customer(customer1).line1("Street 1").city("City").postalCode("12345").country("Country").isDefault(true).build());
        Address address2 = addressRepository.save(Address.builder().customer(customer2).line1("Street 2").city("City").postalCode("54321").country("Country").isDefault(true).build());

        Order order1 = orderRepository.save(Order.builder().customer(customer1).shippingAddress(address1).orderDate(LocalDateTime.now().minusDays(2)).status(OrderStatus.SHIPPED).total(BigDecimal.TEN).build());
        Order order2 = orderRepository.save(Order.builder().customer(customer1).shippingAddress(address1).orderDate(LocalDateTime.now().minusDays(1)).status(OrderStatus.CREATED).total(BigDecimal.ONE).build());
        Order order3 = orderRepository.save(Order.builder().customer(customer2).shippingAddress(address2).orderDate(LocalDateTime.now()).status(OrderStatus.SHIPPED).total(BigDecimal.ZERO).build());

        // 2. Act: Buscar pedidos del customer1 que estén SHIPPED
        mockMvc.perform(get("/api/orders")
                        .param("customerId", customer1.getId().toString())
                        .param("status", "SHIPPED")
                        .param("page", "0")
                        .param("size", "5"))
                // 3. Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.content[0].id", is(order1.getId().intValue())))
                .andExpect(jsonPath("$.content[0].status", is("SHIPPED")));
    }
}
