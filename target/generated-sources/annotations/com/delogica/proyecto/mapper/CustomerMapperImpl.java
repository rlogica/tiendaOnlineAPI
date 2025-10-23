package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.dto.Customer.CustomerCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerDto;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-23T09:58:19+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Eclipse Adoptium)"
)
@Component
public class CustomerMapperImpl implements CustomerMapper {

    @Autowired
    private AddressMapper addressMapper;

    @Override
    public CustomerDto toCustomerDto(Customer customer) {
        if ( customer == null ) {
            return null;
        }

        CustomerDto customerDto = new CustomerDto();

        customerDto.setId( customer.getId() );
        customerDto.setFullName( customer.getFullName() );
        customerDto.setEmail( customer.getEmail() );
        customerDto.setPhone( customer.getPhone() );
        customerDto.setAddresses( addressMapper.toAddressDtoList( customer.getAddresses() ) );
        customerDto.setCreatedAt( customer.getCreatedAt() );
        customerDto.setUpdatedAt( customer.getUpdatedAt() );

        return customerDto;
    }

    @Override
    public Customer toCustomer(CustomerCreateDto createDto) {
        if ( createDto == null ) {
            return null;
        }

        Customer.CustomerBuilder customer = Customer.builder();

        customer.fullName( createDto.getFullName() );
        customer.email( createDto.getEmail() );
        customer.phone( createDto.getPhone() );

        return customer.build();
    }

    @Override
    public Customer toCustomer(CustomerUpdateDto updateDto) {
        if ( updateDto == null ) {
            return null;
        }

        Customer.CustomerBuilder customer = Customer.builder();

        customer.fullName( updateDto.getFullName() );
        customer.email( updateDto.getEmail() );
        customer.phone( updateDto.getPhone() );

        return customer.build();
    }

    @Override
    public void updateCustomerFromEntity(Customer source, Customer target) {
        if ( source == null ) {
            return;
        }

        if ( source.getFullName() != null ) {
            target.setFullName( source.getFullName() );
        }
        if ( source.getEmail() != null ) {
            target.setEmail( source.getEmail() );
        }
        if ( source.getPhone() != null ) {
            target.setPhone( source.getPhone() );
        }
    }
}
