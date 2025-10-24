package com.delogica.proyecto.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable; 
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.Specification.OrderSpecification;


@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final OrderSpecification orderSpecification;

    public OrderService(OrderRepository orderRepository, CustomerService customerService,
            ProductService productService, OrderSpecification orderSpecification) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
        this.orderSpecification = orderSpecification;
    }

    
     // Obtener todos los pedidos aplicando filtros dinámicos y paginación.
    @Transactional(readOnly = true)
    public Page<Order> findAll(Long customerId, LocalDateTime fromDate, LocalDateTime toDate, OrderStatus status, Pageable pageable) {
        Specification<Order> spec = orderSpecification.findByCriteria(customerId, fromDate, toDate, status);
        return orderRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("Pedido no encontrado con id: " + id)
        );
    }   

    // Crea un nuevo pedido, validando todas las reglas de negocio.
    @Transactional
    public Order createOrder(OrderCreateDto createDto) {
        // VALIDAR CLIENTE Y DIRECCIÓN
        Customer customer = customerService.findById(createDto.getCustomerId());

        Address shippingAddress= customerService.findAddressByIdAndCustomer(
            createDto.getCustomerId(),
            createDto.getShippingAddressId()
        );

        // OBTENER TODOS LOS PRODUCTOS EN UNA SOLA CONSULTA (EFICIENCIA) ---
        List<Long> productIds = createDto.getItems().stream()
                .map(OrderItemCreateDto::getProductId)
                .toList();

        List<Product> productsFound = productService.findAllById(productIds);
        
        // Convertir la lista a un mapa para una búsqueda rápida (O(1))
        Map<Long, Product> productMap = productsFound.stream()
                .collect(Collectors.toMap(Product::getId, product -> product));

        // Validar que se encontraron todos los productos solicitados
        if (productIds.size() != productsFound.size()) {
            throw new BusinessRuleException("Uno o más productos no fueron encontrados en la base de datos.");
        }

        // VALIDAR STOCK Y ESTADO DE CADA PRODUCTO ---
        for (OrderItemCreateDto itemDto : createDto.getItems()) {
            Product product = productMap.get(itemDto.getProductId());
            if (!product.isActive()) {
                throw new BusinessRuleException("El producto '" + product.getName() + "' no está activo y no se puede comprar.");
            }
            if (itemDto.getQuantity() > product.getStock()) {
                throw new BusinessRuleException("Stock insuficiente para el producto '" + product.getName() + "'. Solicitado: " + itemDto.getQuantity() + ", Disponible: " + product.getStock());
            }
        }
        
        // CREAR EL PEDIDO, LOS ITEMS Y CALCULAR TOTALES ---
        Order order = new Order();
        order.setCustomer(customer);
        order.setShippingAddress(shippingAddress);
        order.setStatus(OrderStatus.CREATED);

        order.setOrderDate(LocalDateTime.now()); // Establecer la fecha y hora actuales

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemCreateDto itemDto : createDto.getItems()) {
            Product product = productMap.get(itemDto.getProductId());
            
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setUnitPrice(product.getPrice()); // El precio se toma del producto en el momento de la compra
            orderItem.setOrder(order); // Establecer la relación bidireccional
            
            order.getItems().add(orderItem);

            // Calcular el total
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
            
            // --- ACTUALIZAR EL STOCK DEL PRODUCTO ---
            product.setStock(product.getStock() - itemDto.getQuantity());
        }

        order.setTotal(totalAmount);

        // Al guardar el pedido, se guardan los items en cascada (gracias a CascadeType.ALL).
        // JPA/Hibernate también guardará automáticamente los cambios de stock en los productos
        // porque están gestionados dentro de un contexto transaccional.
        return orderRepository.save(order);
    }
    
    // Actualiza el estado de un pedido, validando las transiciones de estado permitidas.
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        OrderStatus currentStatus = order.getStatus();

        // Validar la transición de estado
        checkValidTransition(currentStatus, newStatus);

        // Devolver stock si se cancela
        // Solo se devuelve stock si se cancela desde un estado donde el stock ya estaba descontado
        if (newStatus == OrderStatus.CANCELLED && (currentStatus == OrderStatus.CREATED || currentStatus == OrderStatus.PAID)) {
            restoreStock(order);
        }

        // Aplicar el nuevo estado
        order.setStatus(newStatus);
        
        return orderRepository.save(order);
    }

    /**
     * Valida si una transición de estado es permitida según las reglas de negocio.
     * Reglas: CREATED -> PAID o CANCELLED
     * PAID -> SHIPPED o CANCELLED
     * SHIPPED/CANCELLED -> (ninguno, son estados finales)
     */
    private void checkValidTransition(OrderStatus current, OrderStatus next) {
        if (current == next) {
            return; // No hay cambio, es válido
        }

        switch (current) {
            case CREATED -> {
                if (next == OrderStatus.PAID || next == OrderStatus.CANCELLED) {
                    return; // Transición válida
                }
            }
            case PAID -> {
                // Solo se puede cancelar si no se ha enviado
                // Si está en PAID, no se ha enviado
                if (next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED) {
                    return; // Transición válida
                }
            }
            case SHIPPED, CANCELLED -> // Son estados finales, no se puede salir de ellos
                throw new BusinessRuleException("No se puede cambiar el estado de un pedido que ya está " + current);
        }

        // Si llegamos aquí, la transición no está permitida
        throw new BusinessRuleException("Transición de estado no válida de " + current + " a " + next);
    }

    /**
     * Devuelve el stock de los productos al inventario cuando un pedido se cancela.
     */
    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            // JPA detectará el cambio en la entidad 'product' gestionada
            // y la actualizará en la base de datos al final de la transacción.
            product.setStock(product.getStock() + item.getQuantity());
        }
    }
}
