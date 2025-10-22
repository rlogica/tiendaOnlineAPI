package com.delogica.proyecto.dto.Order;

import com.delogica.proyecto.domain.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter @Getter @NoArgsConstructor
public class OrderStatusUpdateDto {
    @NotNull(message = "El nuevo estado no puede ser nulo")
    private OrderStatus newStatus;
}
