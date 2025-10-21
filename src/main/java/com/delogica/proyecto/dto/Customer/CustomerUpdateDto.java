package com.delogica.proyecto.dto.Customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO para la actualización de un cliente.
 * Los campos son opcionales. Solo los campos que se incluyan en el JSON
 * serán considerados para la actualización.
 */
@Getter @Setter @NoArgsConstructor
public class CustomerUpdateDto {

    @Pattern(regexp = ".*\\S.*", message = "El nombre completo no puede estar en blanco")
    @Size(max = 120, message = "El nombre completo no puede exceder los 120 caracteres")
    private String fullName;

    @Email(message = "El formato del email no es válido")
    @Size(max = 160, message = "El email no puede exceder los 160 caracteres")
    private String email;

    @Size(max = 25, message = "El teléfono no puede exceder los 25 caracteres")
    private String phone;

}

