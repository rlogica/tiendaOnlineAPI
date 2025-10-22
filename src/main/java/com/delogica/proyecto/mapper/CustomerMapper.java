package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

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
        @Mapping(target = "id", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
        @Mapping(target = "updatedAt", ignore = true)
        Customer toCustomer(CustomerCreateDto createDto);

        @Mapping(target = "addresses", ignore = true)
        @Mapping(target = "id", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
        @Mapping(target = "updatedAt", ignore = true)
        Customer toCustomer(CustomerUpdateDto updateDto);

        @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
         @Mapping(target = "addresses", ignore = true)
        @Mapping(target = "id", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
        @Mapping(target = "updatedAt", ignore = true)
        void updateCustomerFromEntity(Customer source, @MappingTarget Customer target);

        List<CustomerDto> toCustomerDtoList(List<Customer> customers);
}
