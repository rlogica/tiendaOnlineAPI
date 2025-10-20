package com.delogica.proyecto.dto.Address;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AddressDto {
    private Long id;
    private String line1;
    private String line2;
    private String city;
    private String postalCode;
    private String country;
    @JsonProperty("isDefault")
    private boolean defaultAddress;
}
