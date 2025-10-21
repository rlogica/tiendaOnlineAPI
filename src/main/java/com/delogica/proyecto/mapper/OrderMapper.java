package com.delogica.proyecto.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.dto.Order.OrderDto;

@Mapper(
        componentModel = "spring",
        uses = {OrderItemMapper.class},
        imports = {OrderDto.class, Order.class} 
)
public interface OrderMapper {
    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "shippingAddress.id", target = "shippingAddressId")
    OrderDto toOrderDto(Order order);
}
