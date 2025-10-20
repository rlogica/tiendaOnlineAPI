package com.delogica.proyecto.dto.Customer;

import com.delogica.proyecto.dto.Address.AddressCreateDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CustomerCreateDto {
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 120, message = "El nombre completo no puede exceder los 120 caracteres")
    private String fullName;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Size(max = 160, message = "El email no puede exceder los 160 caracteres")
    private String email;

    @Size(max = 25, message = "El teléfono no puede exceder los 25 caracteres")
    private String phone;

    @NotNull(message = "La dirección es obligatoria para crear un cliente")
    @Valid // ¡CRÍTICO! Esto activa la validación en los campos del AddressCreateDto
    private AddressCreateDto address;
}
