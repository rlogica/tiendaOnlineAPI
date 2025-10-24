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
import static org.hamcrest.Matchers.hasSize;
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

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.dto.Address.AddressCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderItemRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Pruebas de integración para CustomerController.
 * Utiliza Testcontainers con @ServiceConnection para una configuración automática.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Repositorios para preparar y verificar datos
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ProductRepository productRepository; // Necesario para crear pedidos

    // --- Configuración de Testcontainers ---

    @Container
    @ServiceConnection
    private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>(DockerImageName.parse("mysql:8.0.33"));

    // --- Limpieza de la Base de Datos ---

    @BeforeEach
    void setUp() {
        // Limpiar en orden inverso de dependencia
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        addressRepository.deleteAll();
        productRepository.deleteAll(); // Limpiar productos también si se usan en pedidos
        customerRepository.deleteAll();
    }

    // --- Pruebas para Customer ---

    @Test
    @DisplayName("POST /customers - Debería fallar validación con DTO vacío")
    void testCreateCustomer_ValidationFails_OnEmptyDto() throws Exception {
        CustomerCreateDto createDto = new CustomerCreateDto();

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "fullName"), hasEntry("message", "El nombre completo es obligatorio")))))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "email"), hasEntry("message", "El email es obligatorio")))))
                .andExpect(jsonPath("$.details", hasItem(allOf(hasEntry("field", "address"), hasEntry("message", "La dirección es obligatoria para crear un cliente")))));
    }

    @Test
    @DisplayName("POST /customers - Debería crear un cliente y su primera dirección exitosamente")
    void testCreateCustomer_Success() throws Exception {
        AddressCreateDto addressInfo = new AddressCreateDto();
        addressInfo.setLine1("123 Main St");
        addressInfo.setCity("Anytown");
        addressInfo.setPostalCode("12345");
        addressInfo.setCountry("USA");

        CustomerCreateDto createDto = new CustomerCreateDto();
        createDto.setFullName("John Doe");
        createDto.setEmail("john.doe@example.com");
        createDto.setPhone("555-1234");
        createDto.setAddress(addressInfo);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.fullName", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        // Verificar que se creó el cliente y la dirección en la BD
        List<Customer> customers = customerRepository.findAll();
        assertThat(customers).hasSize(1);
        List<Address> addresses = addressRepository.findAll();
        assertThat(addresses).hasSize(1);
        assertThat(addresses.get(0).getCustomer().getId()).isEqualTo(customers.get(0).getId());
        assertThat(addresses.get(0).isDefault()).isTrue(); // La primera debe ser default
    }

    @Test
    @DisplayName("GET /customers - Debería devolver lista paginada y filtrada")
    void testGetCustomers_FilteredAndPaged() throws Exception {
        // Arrange: Crear clientes
        customerRepository.save(Customer.builder().fullName("Alice Smith").email("alice@example.com").build());
        customerRepository.save(Customer.builder().fullName("Bob Johnson").email("bob@example.com").build());
        customerRepository.save(Customer.builder().fullName("Charlie Alice").email("charliealice@sample.com").build());

        // Act & Assert: Buscar clientes con 'Alice' en el email, paginado
        mockMvc.perform(get("/customers")
                        .param("email", "alice")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "fullName,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(2))) // Alice y Charlie Alice
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(1))) // Solo 1 por página
                .andExpect(jsonPath("$.content[0].fullName", is("Alice Smith"))); // Ordenado por nombre
    }

    @Test
    @DisplayName("GET /customers/{id} - Debería devolver cliente si existe")
    void testGetCustomerById_Found() throws Exception {
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("test@get.com").build());

        mockMvc.perform(get("/customers/{id}", customer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(customer.getId().intValue())))
                .andExpect(jsonPath("$.fullName", is("Test Customer")));
    }

    @Test
    @DisplayName("GET /customers/{id} - Debería devolver 404 si no existe")
    void testGetCustomerById_NotFound() throws Exception {
        mockMvc.perform(get("/customers/{id}", 999L)) // ID inexistente
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    @DisplayName("PUT /customers/{id} - Debería actualizar cliente exitosamente")
    void testUpdateCustomer_Success() throws Exception {
        Customer customer = customerRepository.save(Customer.builder().fullName("Old Name").email("old@email.com").phone("111").build());

        CustomerUpdateDto updateDto = new CustomerUpdateDto();
        updateDto.setFullName("New Name");
        updateDto.setEmail("new@email.com"); // Dejar el phone nulo

        mockMvc.perform(put("/customers/{id}", customer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(customer.getId().intValue())))
                .andExpect(jsonPath("$.fullName", is("New Name")))
                .andExpect(jsonPath("$.email", is("new@email.com")))
                .andExpect(jsonPath("$.phone", is("111"))); // Phone no debería cambiar

        // Verificar en BD
        Optional<Customer> updatedCustomer = customerRepository.findById(customer.getId());
        assertThat(updatedCustomer).isPresent();
        assertThat(updatedCustomer.get().getFullName()).isEqualTo("New Name");
        assertThat(updatedCustomer.get().getEmail()).isEqualTo("new@email.com");
        assertThat(updatedCustomer.get().getPhone()).isEqualTo("111");
    }

    @Test
    @DisplayName("DELETE /customers/{id} - Debería fallar si ha realizado algún pedido")
    void testDeleteCustomer_Fails_WithAnyOrders() throws Exception { 
        // Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Cust With Order").email("order@cust.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Addr").city("C").postalCode("PC").country("Co").isDefault(true).build());
        orderRepository.save(Order.builder().customer(customer).shippingAddress(address).orderDate(LocalDateTime.now()).status(OrderStatus.CREATED).total(BigDecimal.ZERO).build()); 

        // Act & Assert
        mockMvc.perform(delete("/customers/{id}", customer.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("BUSINESS_RULE_VIOLATION")))
                // --- MENSAJE ACTUALIZADO ---
                .andExpect(jsonPath("$.message", containsString("porque tiene pedidos asociados")));
    }

    @Test
    @DisplayName("DELETE /customers/{id} - Debería tener éxito si NO tiene pedidos")
    void testDeleteCustomer_Success_WithNoOrders() throws Exception {
        // Arrange: Crear un cliente SIN pedidos
        Customer customer = customerRepository.save(Customer.builder().fullName("Cust No Order").email("noorder@cust.com").build());
        Address address = addressRepository.save(Address.builder().customer(customer).line1("Addr").city("C").postalCode("PC").country("Co").isDefault(true).build());
        // NO crear pedidos

        // Act & Assert: El delete debe ser exitoso (204)
        mockMvc.perform(delete("/customers/{id}", customer.getId()))
                .andExpect(status().isNoContent());

        // Verify que el cliente y su dirección fueron borrados
        assertThat(customerRepository.findById(customer.getId())).isEmpty();
        assertThat(addressRepository.findById(address.getId())).isEmpty();
    }


    // --- Pruebas para Address ---

    @Test
    @DisplayName("POST /customers/{id}/addresses - Debería fallar validación con DTO vacío")
    void testCreateAddress_ValidationFails_OnEmptyDto() throws Exception {
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("addr@test.com").build());
        AddressCreateDto createDto = new AddressCreateDto();

        mockMvc.perform(post("/customers/{id}/addresses", customer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "line1"),
                                hasEntry("message", "La calle es obligatoria")
                        )
                )))
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "postalCode"),
                                hasEntry("message", "El código postal no puede estar vacío")
                        )
                )))
                .andExpect(jsonPath("$.details", hasItem(
                        allOf(
                                hasEntry("field", "country"),
                                hasEntry("message", "El país no puede estar vacío")
                        )
                )));
    }

    @Test
    @DisplayName("POST /customers/{id}/addresses - Debería añadir dirección y desmarcar antigua default")
    void testCreateAddress_Success_SetsNewDefault() throws Exception {
        // Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("addr@test.com").build());
        Address oldDefault = addressRepository.save(Address.builder().customer(customer).line1("Old Addr").city("Old City").postalCode("Old PC").country("Old Co").isDefault(true).build()); // Dirección default actual

        AddressCreateDto createDto = new AddressCreateDto();
        createDto.setLine1("New Street");
        createDto.setCity("New City");
        createDto.setPostalCode("New PC");
        createDto.setCountry("New Co");
        createDto.setDefaultAddress(true); // Marcar la nueva como default

        // Act
        mockMvc.perform(post("/customers/{id}/addresses", customer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                // Assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.line1", is("New Street")))
                .andExpect(jsonPath("$.isDefault", is(true)));

        // Verify
        Optional<Address> oldAddress = addressRepository.findById(oldDefault.getId());
        assertThat(oldAddress).isPresent();
        assertThat(oldAddress.get().isDefault()).isFalse(); // La antigua ya no debe ser default

        List<Address> allAddresses = addressRepository.findAllByCustomerId(customer.getId());
        assertThat(allAddresses).hasSize(2);
        long defaultCount = allAddresses.stream().filter(Address::isDefault).count();
        assertThat(defaultCount).isEqualTo(1); // Solo debe haber una default
    }

    @Test
    @DisplayName("PUT /customers/{id}/addresses/{addrId}/default - Debería marcar dirección como predeterminada")
    void testSetDefaultAddress_Success() throws Exception {
         // Arrange
        Customer customer = customerRepository.save(Customer.builder().fullName("Test Customer").email("addr@test.com").build());
        Address oldDefault = addressRepository.save(Address.builder().customer(customer).line1("Old Addr").city("Old City").postalCode("Old PC").country("Old Co").isDefault(true).build());
        Address newDefault = addressRepository.save(Address.builder().customer(customer).line1("New Addr").city("New City").postalCode("New PC").country("New Co").isDefault(false).build()); // No es default aún

        // Act
        mockMvc.perform(put("/customers/{id}/addresses/{addrId}/default", customer.getId(), newDefault.getId()))
                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(newDefault.getId().intValue())))
                .andExpect(jsonPath("$.isDefault", is(true)));

         // Verify
        Optional<Address> oldAddress = addressRepository.findById(oldDefault.getId());
        assertThat(oldAddress).isPresent();
        assertThat(oldAddress.get().isDefault()).isFalse(); // La antigua ya no debe ser default

        Optional<Address> currentDefault = addressRepository.findById(newDefault.getId());
        assertThat(currentDefault).isPresent();
        assertThat(currentDefault.get().isDefault()).isTrue(); // La nueva debe ser default
    }
}
