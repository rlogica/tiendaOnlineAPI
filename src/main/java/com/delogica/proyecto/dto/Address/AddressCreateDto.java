package com.delogica.proyecto.dto.Address;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AddressCreateDto {

    @NotBlank(message = "La calle es obligatoria")
    @Size(max = 150, message = "La calle no puede exceder los 150 caracteres")
    private String line1;

    @Size(max = 150, message = "Los detalles no pueden exceder los 150 caracteres")
    private String line2;

    @NotBlank(message = "La ciudad no puede estar vacía")
    @Size(max = 80, message = "La ciudad no puede exceder los 80 caracteres")
    private String city;

    @NotBlank(message = "El código postal no puede estar vacío")
    @Size(max = 20, message = "El código postal no puede exceder los 20 caracteres")
    private String postalCode;

    @NotBlank(message = "El país no puede estar vacío")
    @Size(max = 80, message = "El país no puede exceder los 80 caracteres")
    private String country;

    // Renombrar el campo en Java a "defaultAddress" para evitar la ambigüedad del prefijo "is".
    // Decir a Jackson que en el JSON, este campo debe llamarse "isDefault".
    @JsonProperty("isDefault")
    private boolean defaultAddress = false;
}
