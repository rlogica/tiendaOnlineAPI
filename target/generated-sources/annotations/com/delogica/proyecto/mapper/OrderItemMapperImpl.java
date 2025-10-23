package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.OrderItem.OrderItemDto;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-23T16:13:19+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Eclipse Adoptium)"
)
@Component
public class OrderItemMapperImpl implements OrderItemMapper {

    @Override
    public OrderItemDto toOrderItemDto(OrderItem item) {
        if ( item == null ) {
            return null;
        }

        Long productId = null;
        Long id = null;
        Integer quantity = null;
        BigDecimal unitPrice = null;

        productId = itemProductId( item );
        id = item.getId();
        quantity = item.getQuantity();
        unitPrice = item.getUnitPrice();

        BigDecimal lineTotal = calculateLineTotal(item);

        OrderItemDto orderItemDto = new OrderItemDto( id, productId, quantity, unitPrice, lineTotal );

        return orderItemDto;
    }

    private Long itemProductId(OrderItem orderItem) {
        if ( orderItem == null ) {
            return null;
        }
        Product product = orderItem.getProduct();
        if ( product == null ) {
            return null;
        }
        Long id = product.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
