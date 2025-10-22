package com.delogica.proyecto.dto.Order;

import java.util.List;

import com.delogica.proyecto.dto.OrderItem.OrderItemCreateDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor @Builder
@Setter @Getter @NoArgsConstructor
public class OrderCreateDto {
    @NotNull(message = "El ID del cliente no puede ser nulo")
    @Positive(message = "El ID del cliente debe ser un número positivo")
    private Long customerId;
    
    @NotNull(message = "El ID de la dirección de envío no puede ser nulo")
    @Positive(message = "El ID de la dirección de envío debe ser un número positivo")
    private Long shippingAddressId;
    
    @NotEmpty(message = "El pedido debe contener al menos un artículo")
    @Valid // ¡Importante! Para que se validen los objetos de la lista
    private List<OrderItemCreateDto> items;
}
