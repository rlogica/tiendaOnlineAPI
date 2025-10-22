package com.delogica.proyecto.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.dto.Address.AddressCreateDto;
import com.delogica.proyecto.dto.Address.AddressDto;

@Mapper(
        componentModel = "spring",
        imports = {AddressDto.class, Address.class}
)
public interface AddressMapper {
    @Mapping(source = "default", target = "defaultAddress")
    AddressDto toAddressDto(Address address);
    
    @Mapping(source = "defaultAddress", target = "isDefault")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    Address toAddress(AddressCreateDto createDto);

    List<AddressDto> toAddressDtoList(List<Address> addresses);
}
