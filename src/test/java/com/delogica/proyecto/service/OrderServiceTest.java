package com.delogica.proyecto.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.Order.OrderStatusUpdateDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.repository.OrderRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para OrderService.
 * Aislamos el servicio y "mockeamos" todas sus dependencias.
 * No levanta NADA de Spring. Es instantáneo.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    // Mocks: Dependencias que serán simuladas
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CustomerService customerService;
    @Mock
    private ProductService productService;

    // Instancia bajo prueba: se le inyectarán los mocks
    @InjectMocks
    private OrderService orderService;

    // --- Variables de prueba reutilizables ---
    private Customer mockCustomer;
    private Address mockAddress;
    private Product mockProduct1;
    private Product mockProduct2;
    private OrderCreateDto createDto;

    @BeforeEach
    void setUp() {
        // Configurar los datos de prueba que se usarán en múltiples tests
        mockCustomer = new Customer();
        mockCustomer.setId(1L);

        mockAddress = new Address();
        mockAddress.setId(1L);
        mockAddress.setCustomer(mockCustomer);

        mockProduct1 = new Product();
        mockProduct1.setId(1L);
        mockProduct1.setName("Café Premium");
        mockProduct1.setPrice(new BigDecimal("10.00"));
        mockProduct1.setStock(100);
        mockProduct1.setActive(true);
        
        mockProduct2 = new Product();
        mockProduct2.setId(2L);
        mockProduct2.setName("Taza");
        mockProduct2.setPrice(new BigDecimal("15.00"));
        mockProduct2.setStock(50);
        mockProduct2.setActive(true);

        OrderItemCreateDto item1 = new OrderItemCreateDto(1L, 2); // 2 unidades de Café
        createDto = new OrderCreateDto(1L, 1L, List.of(item1));
    }

    @Test
    @DisplayName("Debería crear un pedido exitosamente (Happy Path)")
    void createOrder_Success() {
        // --- 1. Arrange (Configurar los mocks) ---
        
        // Simular las llamadas de validación
        when(customerService.findById(1L)).thenReturn(mockCustomer);
        when(customerService.findAddressByIdAndCustomer(1L, 1L)).thenReturn(mockAddress);
        
        // Simular la llamada de búsqueda de productos
        when(productService.findAllById(List.of(1L))).thenReturn(List.of(mockProduct1));
        
        // Simular el guardado en el repositorio
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(100L); // Simular que la DB le asigna un ID
            return order;
        });

        // --- 2. Act (Ejecutar el método) ---
        Order result = orderService.createOrder(createDto);

        // --- 3. Assert (Verificar los resultados) ---
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getCustomer()).isEqualTo(mockCustomer);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
        
        // Verificar el cálculo de totales
        // 2 (cantidad) * 10.00 (precio) = 20.00
        assertThat(result.getTotal()).isEqualByComparingTo(new BigDecimal("20.00"));
        
        // Verificar que el stock se descontó
        assertThat(mockProduct1.getStock()).isEqualTo(98); // 100 - 2 = 98

        // Verificar que se llamó al método save
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("Debería lanzar BusinessRuleException por stock insuficiente")
    void createOrder_ShouldThrowException_WhenStockIsInsufficient() {
        // --- 1. Arrange ---
        // Modificamos el DTO para pedir más de lo que hay
        createDto.getItems().get(0).setQuantity(200); // Pedimos 200, hay 100
        
        when(customerService.findById(1L)).thenReturn(mockCustomer);
        when(customerService.findAddressByIdAndCustomer(1L, 1L)).thenReturn(mockAddress);
        when(productService.findAllById(List.of(1L))).thenReturn(List.of(mockProduct1));

        // --- 2. Act & 3. Assert ---
        // Verificamos que se lanza la excepción correcta
        assertThatThrownBy(() -> orderService.createOrder(createDto))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Stock insuficiente");
            
        // Verificar que el stock NO se descontó (la operación falló antes)
        assertThat(mockProduct1.getStock()).isEqualTo(100);

        // Verificar que NUNCA se intentó guardar el pedido
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Debería cambiar el estado de CREATED a PAID")
    void updateOrderStatus_ValidTransition_CreatedToPaid() {
        // --- 1. Arrange ---
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setStatus(OrderStatus.CREATED);
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        OrderStatusUpdateDto updateDto = new OrderStatusUpdateDto(OrderStatus.PAID);

        // --- 2. Act ---
        Order result = orderService.updateOrderStatus(1L, updateDto.getNewStatus());

        // --- 3. Assert ---
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(orderRepository, times(1)).save(mockOrder);
    }

    @Test
    @DisplayName("Debería lanzar BusinessRuleException por transición inválida (SHIPPED a PAID)")
    void updateOrderStatus_InvalidTransition_ShippedToPaid() {
        // --- 1. Arrange ---
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setStatus(OrderStatus.SHIPPED);
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));
        
        OrderStatusUpdateDto updateDto = new OrderStatusUpdateDto(OrderStatus.PAID);

        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, updateDto.getNewStatus()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("No se puede cambiar el estado de un pedido que ya está SHIPPED");
            
        // Verificar que NUNCA se intentó guardar
        verify(orderRepository, never()).save(any(Order.class));
    }

     
    @Test
    @DisplayName("Debería restaurar el stock al cancelar un pedido")
    void updateOrderStatus_ShouldRestoreStock_WhenCancelling() {
        // --- 1. Arrange ---
        // El producto1 tiene 98 de stock (ya se vendieron 2)
        mockProduct1.setStock(98);
        
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setStatus(OrderStatus.PAID); // Estado desde el que se puede cancelar
        
        OrderItem item = new OrderItem();
        item.setProduct(mockProduct1);
        item.setQuantity(2);
        
        mockOrder.setItems(List.of(item));
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);
        
        OrderStatusUpdateDto updateDto = new OrderStatusUpdateDto(OrderStatus.CANCELLED);

        // --- 2. Act ---
        Order result = orderService.updateOrderStatus(1L, updateDto.getNewStatus());

        // --- 3. Assert ---
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        
        // Verificar que el stock se restauró
        assertThat(mockProduct1.getStock()).isEqualTo(100); // 98 + 2 = 100
        verify(orderRepository, times(1)).save(mockOrder);
    }
    
}
