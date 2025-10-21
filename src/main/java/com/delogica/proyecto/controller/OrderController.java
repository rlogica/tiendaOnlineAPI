package com.delogica.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.Order.OrderDto;
import com.delogica.proyecto.mapper.OrderMapper;
import com.delogica.proyecto.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("${spring.basePath}/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    // ! Obtener todos los orders, de forma paginada y filtrada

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
    
    
}
