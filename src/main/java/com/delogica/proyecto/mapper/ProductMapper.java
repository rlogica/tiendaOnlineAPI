package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {ProductDto.class, Product.class} 
)
public interface ProductMapper {
    ProductDto toProductDto(Product product);

    Product toProduct(ProductCreateDto productCreateDto);

    // Actualiza una entidad Product existente con datos de ProductUpdateDto
    void updateProductFromDto(ProductUpdateDto updateDto, @MappingTarget Product product);

    List<ProductDto> toProductDtoList(List<Product> products);

    
}
