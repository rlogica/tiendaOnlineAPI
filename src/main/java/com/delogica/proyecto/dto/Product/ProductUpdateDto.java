package com.delogica.proyecto.dto.Product;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter @Builder
public class ProductUpdateDto {

    @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
    @Size(max = 150, message = "El nombre no puede exceder los 150 caracteres")
    private String name;

    private String description;

    @Positive(message = "El precio debe ser un valor positivo")
    private BigDecimal price;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private Boolean active;
}