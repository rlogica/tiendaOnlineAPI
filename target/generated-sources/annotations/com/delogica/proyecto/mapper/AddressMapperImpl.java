package com.delogica.proyecto.mapper;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.dto.Address.AddressCreateDto;
import com.delogica.proyecto.dto.Address.AddressDto;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-23T16:30:15+0200",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Eclipse Adoptium)"
)
@Component
public class AddressMapperImpl implements AddressMapper {

    @Override
    public AddressDto toAddressDto(Address address) {
        if ( address == null ) {
            return null;
        }

        AddressDto addressDto = new AddressDto();

        addressDto.setDefaultAddress( address.isDefault() );
        addressDto.setId( address.getId() );
        addressDto.setLine1( address.getLine1() );
        addressDto.setLine2( address.getLine2() );
        addressDto.setCity( address.getCity() );
        addressDto.setPostalCode( address.getPostalCode() );
        addressDto.setCountry( address.getCountry() );

        return addressDto;
    }

    @Override
    public Address toAddress(AddressCreateDto createDto) {
        if ( createDto == null ) {
            return null;
        }

        Address.AddressBuilder address = Address.builder();

        address.isDefault( createDto.isDefaultAddress() );
        address.line1( createDto.getLine1() );
        address.line2( createDto.getLine2() );
        address.city( createDto.getCity() );
        address.postalCode( createDto.getPostalCode() );
        address.country( createDto.getCountry() );

        return address.build();
    }

    @Override
    public List<AddressDto> toAddressDtoList(List<Address> addresses) {
        if ( addresses == null ) {
            return null;
        }

        List<AddressDto> list = new ArrayList<AddressDto>( addresses.size() );
        for ( Address address : addresses ) {
            list.add( toAddressDto( address ) );
        }

        return list;
    }
}
