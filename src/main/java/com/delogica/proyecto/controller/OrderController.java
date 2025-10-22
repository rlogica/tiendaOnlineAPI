package com.delogica.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.Order.OrderDto;
import com.delogica.proyecto.dto.Order.OrderStatusUpdateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.mapper.OrderMapper;
import com.delogica.proyecto.service.OrderService;

import jakarta.validation.Valid;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;



@RestController
@RequestMapping("${spring.basePath}/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    // Obtener todos los orders, de forma paginada y filtrada
    @GetMapping
    public ResponseEntity<Page<OrderDto>> getOrders(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {

        Page<Order> orderPage = orderService.findAll(customerId, fromDate, toDate, status, pageable);
        Page<OrderDto> orderDtoPage = orderPage.map(orderMapper::toOrderDto);
        return new ResponseEntity<>(orderDtoPage, HttpStatus.OK);
    }

    // Obtener order por id
    @GetMapping("{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long orderId) {
        Order order = orderService.findById(orderId);
        OrderDto orderDto = orderMapper.toOrderDto(order);
        return new ResponseEntity<>(orderDto, HttpStatus.OK);
    }

    // Crear un nuevo pedido
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody OrderCreateDto createDto) {
        // Llama al servicio, que contiene toda la lógica de negocio.
        Order newOrder = orderService.createOrder(createDto);
        
        // Mapea la entidad Order devuelta a un OrderDto para la respuesta.
        OrderDto responseDto = orderMapper.toOrderDto(newOrder);
        
        // Devuelve la respuesta con el DTO y el código de estado correcto.
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    // Actualizar estado de un pedido
    @PutMapping("{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateDto updateDto) {
        
        Order updatedOrder = orderService.updateOrderStatus(id, updateDto.getNewStatus());
        OrderDto responseDto = orderMapper.toOrderDto(updatedOrder);

        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
    
}
