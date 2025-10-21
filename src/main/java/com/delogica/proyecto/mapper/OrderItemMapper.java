package com.delogica.proyecto.mapper;

import java.math.BigDecimal;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.dto.OrderItem.OrderItemDto;


@Mapper(
        componentModel = "spring",
        imports = {OrderItemDto.class, OrderItem.class} 
)
public interface OrderItemMapper {
    @Mapping(source = "product.id", target = "productId")
    @Mapping(target = "lineTotal", expression = "java(calculateLineTotal(item))")
    OrderItemDto toOrderItemDto(OrderItem item);

    default BigDecimal calculateLineTotal(OrderItem item) {
        if (item.getUnitPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }
        return item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
    }
}
