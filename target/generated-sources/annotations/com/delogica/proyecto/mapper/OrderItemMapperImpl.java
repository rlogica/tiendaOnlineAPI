package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.OrderItem;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.OrderItem.OrderItemDto;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-21T16:15:06+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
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
