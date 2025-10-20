package com.delogica.proyecto.dto.Customer;
import java.time.LocalDateTime;
import java.util.List;

import com.delogica.proyecto.dto.Address.AddressDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private List<AddressDto> addresses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
}
