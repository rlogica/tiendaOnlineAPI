package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Order;
import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.dto.Order.OrderDto;
import com.delogica.proyecto.dto.OrderItem.OrderItemDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-22T12:45:39+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class OrderMapperImpl implements OrderMapper {

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public OrderDto toOrderDto(Order order) {
        if ( order == null ) {
            return null;
        }

        OrderDto.OrderDtoBuilder orderDto = OrderDto.builder();

        orderDto.customerId( orderCustomerId( order ) );
        orderDto.shippingAddressId( orderShippingAddressId( order ) );
        orderDto.id( order.getId() );
        orderDto.items( orderItemListToOrderItemDtoList( order.getItems() ) );
        orderDto.orderDate( order.getOrderDate() );
        orderDto.status( order.getStatus() );
        orderDto.total( order.getTotal() );

        return orderDto.build();
    }

    private Long orderCustomerId(Order order) {
        if ( order == null ) {
            return null;
        }
        Customer customer = order.getCustomer();
        if ( customer == null ) {
            return null;
        }
        Long id = customer.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private Long orderShippingAddressId(Order order) {
        if ( order == null ) {
            return null;
        }
        Address shippingAddress = order.getShippingAddress();
        if ( shippingAddress == null ) {
            return null;
        }
        Long id = shippingAddress.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    protected List<OrderItemDto> orderItemListToOrderItemDtoList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderItemDto> list1 = new ArrayList<OrderItemDto>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( orderItemMapper.toOrderItemDto( orderItem ) );
        }

        return list1;
    }
}
