package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-22T10:33:24+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class ProductMapperImpl implements ProductMapper {

    @Override
    public ProductDto toProductDto(Product product) {
        if ( product == null ) {
            return null;
        }

        ProductDto productDto = new ProductDto();

        productDto.setActive( product.isActive() );
        productDto.setCreatedAt( product.getCreatedAt() );
        productDto.setDescription( product.getDescription() );
        productDto.setId( product.getId() );
        productDto.setName( product.getName() );
        productDto.setPrice( product.getPrice() );
        productDto.setSku( product.getSku() );
        productDto.setStock( product.getStock() );
        productDto.setUpdatedAt( product.getUpdatedAt() );

        return productDto;
    }

    @Override
    public Product toProduct(ProductCreateDto productCreateDto) {
        if ( productCreateDto == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        product.description( productCreateDto.getDescription() );
        product.name( productCreateDto.getName() );
        product.price( productCreateDto.getPrice() );
        product.sku( productCreateDto.getSku() );
        product.stock( productCreateDto.getStock() );

        return product.build();
    }

    @Override
    public Product toProduct(ProductUpdateDto productUpdateDto) {
        if ( productUpdateDto == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        if ( productUpdateDto.getActive() != null ) {
            product.active( productUpdateDto.getActive() );
        }
        product.description( productUpdateDto.getDescription() );
        product.name( productUpdateDto.getName() );
        product.price( productUpdateDto.getPrice() );
        product.stock( productUpdateDto.getStock() );

        return product.build();
    }

    @Override
    public void updateProductFromEntity(Product source, Product target) {
        if ( source == null ) {
            return;
        }

        target.setActive( source.isActive() );
        if ( source.getDescription() != null ) {
            target.setDescription( source.getDescription() );
        }
        if ( source.getName() != null ) {
            target.setName( source.getName() );
        }
        if ( source.getPrice() != null ) {
            target.setPrice( source.getPrice() );
        }
        if ( source.getStock() != null ) {
            target.setStock( source.getStock() );
        }
    }
}
