package com.delogica.proyecto.dto.Product;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProductUpdateDto {

    @Size(max = 150, message = "El nombre no puede exceder los 150 caracteres")
    private String name;

    private String description;

    @Positive(message = "El precio debe ser un valor positivo")
    private BigDecimal price;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private Boolean active;
}