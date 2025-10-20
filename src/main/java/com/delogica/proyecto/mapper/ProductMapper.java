package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductDto;

@Mapper(
        componentModel = "spring",
        imports = {ProductDto.class, Product.class} 
)
public interface ProductMapper {
    ProductDto toProductDto(Product product);

    List<ProductDto> toProductDtoList(List<Product> products);

    
}
