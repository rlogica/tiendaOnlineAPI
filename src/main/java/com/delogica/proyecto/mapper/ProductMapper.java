package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;

@Mapper(
        componentModel = "spring",
        imports = {ProductDto.class, Product.class} 
)
public interface ProductMapper {
    ProductDto toProductDto(Product product);

    Product toProduct(ProductCreateDto productCreateDto);

    Product toProduct(ProductUpdateDto productUpdateDto);

    List<ProductDto> toProductDtoList(List<Product> products);
}
