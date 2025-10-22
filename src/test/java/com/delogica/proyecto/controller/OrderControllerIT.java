package com.delogica.proyecto.controller;

import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración para OrderController.
 * Carga el contexto completo de Spring y usa una DB en memoria (H2).
 * El sufijo IT (Integration Test) se usa para distinguirlo de los tests unitarios.
 */
@SpringBootTest
@AutoConfigureMockMvc // Configura MockMvc para simular peticiones HTTP
@ActiveProfiles("test") // Usa el application-test.yml
@Transactional // Cada test se ejecuta en una transacción que se revierte al final
class OrderControllerIT { // <--- Nombre de clase actualizado

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // Para convertir objetos Java a JSON

    @Test
    @DisplayName("Debería fallar la creación de pedido (400) si el DTO no es válido")
    void createOrder_ShouldFail_WhenDtoIsInvalid() throws Exception {
        // --- 1. Arrange ---
        // Creamos un DTO inválido (falta customerId, items vacíos)
        OrderCreateDto invalidDto = new OrderCreateDto(null, null, Collections.emptyList());

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
            
            // Esperamos un error 400 Bad Request
            .andExpect(status().isBadRequest())
            
            // Verificamos el contrato de error uniforme (ApiError)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            
            // Verificamos que los mensajes de error de validación están presentes
            .andExpect(jsonPath("$.details[?(@.field == 'customerId')]").exists())
            .andExpect(jsonPath("$.details[?(@.field == 'shippingAddressId')]").exists())
            .andExpect(jsonPath("$.details[?(@.field == 'items')]").exists());
    }

    @Test
    @DisplayName("Debería fallar la creación de pedido (400) si un item DTO no es válido")
    void createOrder_ShouldFail_WhenItemDtoIsInvalid() throws Exception {
        // --- 1. Arrange ---
        // Creamos un DTO con un item inválido (productId nulo, cantidad negativa)
        OrderItemCreateDto invalidItem = new OrderItemCreateDto(null, -1);
        OrderCreateDto invalidDto = new OrderCreateDto(1L, 1L, List.of(invalidItem));

        // --- 2. Act & 3. Assert ---
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
            
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            
            // Verificamos los mensajes de error de los campos anidados
            .andExpect(jsonPath("$.details[?(@.field == 'items[0].productId')]").exists())
            .andExpect(jsonPath("$.details[?(@.field == 'items[0].quantity')]").exists());
    }
    
    // NOTA: Para probar el "Happy Path" de la creación de un pedido, necesitaríamos
    // insertar datos de prueba (un cliente, una dirección, un producto) en la H2
    // antes de ejecutar el test, usando @Sql o un @BeforeEach.
}