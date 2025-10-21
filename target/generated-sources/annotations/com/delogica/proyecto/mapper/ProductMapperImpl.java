package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-21T09:16:12+0200",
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
    public void updateProductFromDto(ProductUpdateDto updateDto, Product product) {
        if ( updateDto == null ) {
            return;
        }

        if ( updateDto.getActive() != null ) {
            product.setActive( updateDto.getActive() );
        }
        if ( updateDto.getDescription() != null ) {
            product.setDescription( updateDto.getDescription() );
        }
        if ( updateDto.getName() != null ) {
            product.setName( updateDto.getName() );
        }
        if ( updateDto.getPrice() != null ) {
            product.setPrice( updateDto.getPrice() );
        }
        if ( updateDto.getStock() != null ) {
            product.setStock( updateDto.getStock() );
        }
    }

    @Override
    public List<ProductDto> toProductDtoList(List<Product> products) {
        if ( products == null ) {
            return null;
        }

        List<ProductDto> list = new ArrayList<ProductDto>( products.size() );
        for ( Product product : products ) {
            list.add( toProductDto( product ) );
        }

        return list;
    }
}
