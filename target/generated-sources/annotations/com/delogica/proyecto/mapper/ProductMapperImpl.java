package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-23T16:13:19+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Eclipse Adoptium)"
)
@Component
public class ProductMapperImpl implements ProductMapper {

    @Override
    public ProductDto toProductDto(Product product) {
        if ( product == null ) {
            return null;
        }

        ProductDto productDto = new ProductDto();

        productDto.setId( product.getId() );
        productDto.setSku( product.getSku() );
        productDto.setName( product.getName() );
        productDto.setDescription( product.getDescription() );
        productDto.setPrice( product.getPrice() );
        productDto.setStock( product.getStock() );
        productDto.setActive( product.isActive() );
        productDto.setCreatedAt( product.getCreatedAt() );
        productDto.setUpdatedAt( product.getUpdatedAt() );

        return productDto;
    }

    @Override
    public Product toProduct(ProductCreateDto productCreateDto) {
        if ( productCreateDto == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        product.sku( productCreateDto.getSku() );
        product.name( productCreateDto.getName() );
        product.description( productCreateDto.getDescription() );
        product.price( productCreateDto.getPrice() );
        product.stock( productCreateDto.getStock() );

        return product.build();
    }

    @Override
    public Product toProduct(ProductUpdateDto productUpdateDto) {
        if ( productUpdateDto == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        product.name( productUpdateDto.getName() );
        product.description( productUpdateDto.getDescription() );
        product.price( productUpdateDto.getPrice() );
        product.stock( productUpdateDto.getStock() );
        if ( productUpdateDto.getActive() != null ) {
            product.active( productUpdateDto.getActive() );
        }

        return product.build();
    }

    @Override
    public void updateProductFromEntity(Product source, Product target) {
        if ( source == null ) {
            return;
        }

        if ( source.getName() != null ) {
            target.setName( source.getName() );
        }
        if ( source.getDescription() != null ) {
            target.setDescription( source.getDescription() );
        }
        if ( source.getPrice() != null ) {
            target.setPrice( source.getPrice() );
        }
        if ( source.getStock() != null ) {
            target.setStock( source.getStock() );
        }
        target.setActive( source.isActive() );
    }
}
