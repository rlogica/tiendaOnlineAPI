package com.delogica.proyecto.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.dto.Product.ProductCreateDto;
import com.delogica.proyecto.dto.Product.ProductDto;
import com.delogica.proyecto.dto.Product.ProductUpdateDto;
import com.delogica.proyecto.mapper.ProductMapper;
import com.delogica.proyecto.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping("${spring.basePath}/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper){
        this.productService = productService;
        this.productMapper = productMapper;
    }

    // Obtener todos los products, de forma paginada y filtrada
    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {

        Page<Product> productPage = productService.getAllProducts(name, active, pageable);
        Page<ProductDto> productDtoPage = productPage.map(productMapper::toProductDto);

        return new ResponseEntity<>(productDtoPage, HttpStatus.OK);
    }

    // Obtener producto by id
    @GetMapping("{productId}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long productId) {
        Product product = productService.getProductById(productId);
        ProductDto productDto = productMapper.toProductDto(product);
        return new ResponseEntity<>(productDto, HttpStatus.OK);
    }
    
    // Crear producto
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductCreateDto productCreateDto) {
        Product product = productMapper.toProduct(productCreateDto);
        Product createdProduct = productService.createProduct(product);
        ProductDto createdProductDto = productMapper.toProductDto(createdProduct);
        return new ResponseEntity<>(createdProductDto, HttpStatus.CREATED);
    }

    // Actualizar producto
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDto> updateProduct
            (@PathVariable Long productId, 
            @Valid @RequestBody ProductUpdateDto productUpdateDto) {

        Product productToUpdate = productMapper.toProduct(productUpdateDto);
        Product updatedProduct = productService.updateProduct(productId, productToUpdate);
        ProductDto updatedProductDto = productMapper.toProductDto(updatedProduct);

        return new ResponseEntity<>(updatedProductDto, HttpStatus.OK);
    }

    // Borrar producto (baja lógica, activar/desactivar)
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long productId) {
        productService.desactivate(productId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    
}
