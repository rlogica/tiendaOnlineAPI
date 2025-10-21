package com.delogica.proyecto.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Order.OrderCreateDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.repository.OrderRepository;

import jakarta.transaction.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, CustomerService customerService,
            ProductService productService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
    }

    // Crea un nuevo pedido, validando todas las reglas de negocio.
    @Transactional
    public Order createOrder(OrderCreateDto createDto) {
        // VALIDAR CLIENTE Y DIRECCIÓN
        Customer customer = customerService.getCustomerById(createDto.getCustomerId());

        Address shippingAddress= customerService.getAddressByIdAndCustomer(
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
    
}
