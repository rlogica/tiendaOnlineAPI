package com.delogica.proyecto.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${spring.basePath}/products")
@Tag(name = "Productos", description = "API para la gestión del catálogo de productos") // Etiqueta para agrupar en Swagger
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper){
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @Operation(summary = "Obtener lista paginada de productos",
               description = "Devuelve una lista paginada de productos, permitiendo filtrar por nombre (parcial, case-insensitive) y estado activo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = Page.class))) // Indica que devuelve una Página
    })
    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {
        log.info("ProductController.getProducts - INICIO");
        Page<Product> productPage = productService.findAll(name, active, pageable);
        Page<ProductDto> productDtoPage = productPage.map(productMapper::toProductDto);

        log.info("ProductController.getProducts - FIN");
        return new ResponseEntity<>(productDtoPage, HttpStatus.OK);
    }

    @Operation(summary = "Obtener un producto por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))) // Referenciar clase ApiError
    })
    @GetMapping("{productId}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long productId) {
        log.info("ProductController.getProductById - INICIO");
        Product product = productService.findById(productId);
        ProductDto productDto = productMapper.toProductDto(product);
        log.info("ProductController.getProductById - FIN");
        return new ResponseEntity<>(productDto, HttpStatus.OK);
    }
    
    @Operation(summary = "Crear un nuevo producto",
               description = "Crea un nuevo producto. Si no se proporciona SKU, se genera uno automáticamente. El producto se crea como activo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos (fallo de validación)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto, el SKU proporcionado ya existe",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductCreateDto productCreateDto) {
        log.info("ProductController.createProduct - INICIO");
        Product product = productMapper.toProduct(productCreateDto);
        Product createdProduct = productService.createProduct(product);
        ProductDto createdProductDto = productMapper.toProductDto(createdProduct);
        log.info("ProductController.createProduct - FIN");
        return new ResponseEntity<>(createdProductDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar un producto existente",
               description = "Actualiza los campos proporcionados de un producto existente. Los campos no incluidos en el cuerpo de la petición no se modificarán.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDto> updateProduct
            (@PathVariable Long productId, 
            @Valid @RequestBody ProductUpdateDto productUpdateDto) {

        log.info("ProductController.updateProduct - INICIO");
        Product productToUpdate = productMapper.toProduct(productUpdateDto);
        Product updatedProduct = productService.updateProduct(productId, productToUpdate);
        ProductDto updatedProductDto = productMapper.toProductDto(updatedProduct);

        log.info("ProductController.updateProduct - FIN");
        return new ResponseEntity<>(updatedProductDto, HttpStatus.OK);
    }

    @Operation(summary = "Realizar baja lógica de un producto",
               description = "Marca un producto como inactivo (soft delete). El producto no se elimina físicamente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto marcado como inactivo exitosamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProductById(@PathVariable Long productId) {
        log.info("ProductController.deleteProductById - INICIO");
        productService.desactivate(productId);
        log.info("ProductController.deleteProductById - FIN");
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    
}
