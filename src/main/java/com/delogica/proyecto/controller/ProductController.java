package com.delogica.proyecto.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Customer.CustomerDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.mapper.ProductMapper;
import com.delogica.proyecto.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("${spring.basePath}/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper){
        this.productService = productService;
        this.productMapper = productMapper;
    }

    // Get all products, de forma paginada y filtrada
    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {

        Page<Product> productPage = productService.getAllProducts(name, active, pageable);
        Page<ProductDto> productDtoPage = productPage.map(productMapper::toProductDto);

        return ResponseEntity.ok(productDtoPage);
    }
    
}
