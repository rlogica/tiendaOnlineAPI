package com.delogica.proyecto.dto.Order;

import com.delogica.proyecto.domain.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;

@AllArgsConstructor
@Setter @Getter @NoArgsConstructor @Builder
public class OrderStatusUpdateDto {
    @NotNull(message = "El nuevo estado no puede ser nulo")
    private OrderStatus newStatus;
}
