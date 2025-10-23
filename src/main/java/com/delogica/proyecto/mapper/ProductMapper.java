package com.delogica.proyecto.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;

@Mapper(
        componentModel = "spring",
        // Aplicar la estrategia IGNORE para las actualizaciones
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {ProductDto.class, Product.class} 
)
public interface ProductMapper {
    ProductDto toProductDto(Product product);

    // Crear
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "active", ignore = true) // 'active' se establece en el servicio al crear
    Product toProduct(ProductCreateDto productCreateDto);

    // Actualizar
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "sku", ignore = true) // El SKU no se debe modificar
    Product toProduct(ProductUpdateDto productUpdateDto);

    /**
     * Método de actualización que aplica los cambios de un DTO a una entidad existente.
     * No crea una nueva instancia, sino que modifica la entidad 'product' pasada.
     * Ignora los campos que no deben ser modificados.
     */ 
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "sku", ignore = true) 
    void updateProductFromEntity(Product source, @MappingTarget Product target);

    // List<ProductDto> toProductDtoList(List<Product> products);
}
