package com.delogica.proyecto.dto.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.dto.OrderItem.OrderItemDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor @Builder
@Setter @Getter @NoArgsConstructor
public class OrderDto {
    private Long id;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private Long customerId;
    private Long shippingAddressId;
    private List<OrderItemDto> items;
    private BigDecimal total;
    
}
