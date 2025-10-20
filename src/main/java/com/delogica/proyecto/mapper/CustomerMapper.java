package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.dto.Customer.CustomerCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import com.delogica.proyecto.dto.Customer.CustomerDto;

@Mapper(
        componentModel = "spring",
        uses = {AddressMapper.class}, //! Ya que Customer tiene una lista de Address
        imports = {CustomerDto.class, Customer.class, 
                CustomerCreateDto.class, CustomerUpdateDto.class} 
)
public interface CustomerMapper {
        CustomerDto toCustomerDto(Customer customer); // that name is a convention 
        
        //Ignorar el campo 'addresses' porque se maneja por separado
        //en el controlador para crear la primera dirección.
        @Mapping(target = "addresses", ignore = true)
        Customer toCustomer(CustomerCreateDto createDto);

        Customer toCustomer(CustomerUpdateDto updateDto);

        List<CustomerDto> toCustomerDtoList(List<Customer> customers);
}
