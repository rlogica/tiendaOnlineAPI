package com.delogica.proyecto.controller;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.Order.OrderDto;
import com.delogica.proyecto.dto.Order.OrderStatusUpdateDto;
import com.delogica.proyecto.mapper.OrderMapper;
import com.delogica.proyecto.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${spring.basePath}/orders")
@Tag(name = "Pedidos", description = "API para la gestión de pedidos de clientes")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @Operation(summary = "Obtener lista paginada de pedidos",
               description = "Devuelve una lista paginada de pedidos, permitiendo filtrar por ID de cliente, rango de fechas (fromDate, toDate) y estado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de pedidos obtenida exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = Page.class)))
    })
    @GetMapping
    public ResponseEntity<Page<OrderDto>> getOrders(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {
        log.info("OrderController.getOrders - INICIO");
        Page<Order> orderPage = orderService.findAll(customerId, fromDate, toDate, status, pageable);
        Page<OrderDto> orderDtoPage = orderPage.map(orderMapper::toOrderDto);
        log.info("OrderController.getOrders - FIN");
        return new ResponseEntity<>(orderDtoPage, HttpStatus.OK);
    }

    @Operation(summary = "Obtener un pedido por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @GetMapping("{orderId}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long orderId) {
        log.info("OrderController.getOrderById - INICIO");
        Order order = orderService.findById(orderId);
        OrderDto orderDto = orderMapper.toOrderDto(order);
        log.info("OrderController.getOrderById - FIN");
        return new ResponseEntity<>(orderDto, HttpStatus.OK);
    }

    @Operation(summary = "Crear un nuevo pedido",
               description = "Crea un nuevo pedido para un cliente, validando stock y calculando totales.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos (fallo de validación)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Cliente, dirección o producto no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. stock insuficiente, producto inactivo, dirección no pertenece al cliente)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody OrderCreateDto createDto) {
        log.info("OrderController.createOrder - INICIO");
        // Llama al servicio, que contiene toda la lógica de negocio.
        Order newOrder = orderService.createOrder(createDto);
        
        // Mapea la entidad Order devuelta a un OrderDto para la respuesta.
        OrderDto responseDto = orderMapper.toOrderDto(newOrder);
        
        log.info("OrderController.createOrder - FIN");
        // Devuelve la respuesta con el DTO y el código de estado correcto.
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar el estado de un pedido",
               description = "Permite cambiar el estado de un pedido siguiendo las transiciones válidas (CREATED -> PAID/CANCELLED, PAID -> SHIPPED/CANCELLED). Si se cancela, restaura el stock.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado del pedido actualizado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos (ej. estado nulo)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (transición de estado inválida)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PutMapping("{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusUpdateDto updateDto) {
        log.info("OrderController.updateOrderStatus - INICIO");
        Order updatedOrder = orderService.updateOrderStatus(orderId, updateDto.getNewStatus());
        OrderDto responseDto = orderMapper.toOrderDto(updatedOrder);

        log.info("OrderController.updateOrderStatus - FIN");
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
    
}
