package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.dto.Customer.CustomerCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerDto;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-22T10:32:35+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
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

        customerDto.setAddresses( addressMapper.toAddressDtoList( customer.getAddresses() ) );
        customerDto.setCreatedAt( customer.getCreatedAt() );
        customerDto.setEmail( customer.getEmail() );
        customerDto.setFullName( customer.getFullName() );
        customerDto.setId( customer.getId() );
        customerDto.setPhone( customer.getPhone() );
        customerDto.setUpdatedAt( customer.getUpdatedAt() );

        return customerDto;
    }

    @Override
    public Customer toCustomer(CustomerCreateDto createDto) {
        if ( createDto == null ) {
            return null;
        }

        Customer.CustomerBuilder customer = Customer.builder();

        customer.email( createDto.getEmail() );
        customer.fullName( createDto.getFullName() );
        customer.phone( createDto.getPhone() );

        return customer.build();
    }

    @Override
    public Customer toCustomer(CustomerUpdateDto updateDto) {
        if ( updateDto == null ) {
            return null;
        }

        Customer.CustomerBuilder customer = Customer.builder();

        customer.email( updateDto.getEmail() );
        customer.fullName( updateDto.getFullName() );
        customer.phone( updateDto.getPhone() );

        return customer.build();
    }

    @Override
    public void updateCustomerFromEntity(Customer source, Customer target) {
        if ( source == null ) {
            return;
        }

        if ( source.getEmail() != null ) {
            target.setEmail( source.getEmail() );
        }
        if ( source.getFullName() != null ) {
            target.setFullName( source.getFullName() );
        }
        if ( source.getPhone() != null ) {
            target.setPhone( source.getPhone() );
        }
    }

    @Override
    public List<CustomerDto> toCustomerDtoList(List<Customer> customers) {
        if ( customers == null ) {
            return null;
        }

        List<CustomerDto> list = new ArrayList<CustomerDto>( customers.size() );
        for ( Customer customer : customers ) {
            list.add( toCustomerDto( customer ) );
        }

        return list;
    }
}
