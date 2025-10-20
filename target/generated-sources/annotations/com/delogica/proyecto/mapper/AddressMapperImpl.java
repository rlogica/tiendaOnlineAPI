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
    date = "2025-10-20T10:15:34+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251001-1143, environment: Java 21.0.8 (Eclipse Adoptium)"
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
        addressDto.setCity( address.getCity() );
        addressDto.setCountry( address.getCountry() );
        addressDto.setId( address.getId() );
        addressDto.setLine1( address.getLine1() );
        addressDto.setLine2( address.getLine2() );
        addressDto.setPostalCode( address.getPostalCode() );

        return addressDto;
    }

    @Override
    public Address toAddress(AddressCreateDto createDto) {
        if ( createDto == null ) {
            return null;
        }

        Address.AddressBuilder address = Address.builder();

        address.isDefault( createDto.isDefaultAddress() );
        address.city( createDto.getCity() );
        address.country( createDto.getCountry() );
        address.line1( createDto.getLine1() );
        address.line2( createDto.getLine2() );
        address.postalCode( createDto.getPostalCode() );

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
