package com.delogica.proyecto.controller;

// import java.util.ArrayList;
// import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.dto.Address.AddressCreateDto;
import com.delogica.proyecto.dto.Address.AddressDto;
import com.delogica.proyecto.dto.Customer.CustomerCreateDto;
import com.delogica.proyecto.dto.Customer.CustomerDto;
import com.delogica.proyecto.dto.Customer.CustomerUpdateDto;
import com.delogica.proyecto.mapper.AddressMapper;
import com.delogica.proyecto.mapper.CustomerMapper;
import com.delogica.proyecto.service.CustomerService;

import jakarta.validation.Valid;




@RestController
@RequestMapping("${spring.basePath}/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final AddressMapper addressMapper;

    public CustomerController(CustomerService customerService, CustomerMapper customerMapper, AddressMapper addressMapper){
        this.customerService = customerService;
        this.customerMapper = customerMapper;
        this.addressMapper = addressMapper;
    }

    //Obtener todos los customers, de forma paginada y filtrada
    /**
     * Endpoint para obtener clientes de forma paginada y filtrada.
     * @param email Filtro opcional por email.
     * @param pageable Parámetros de paginación inyectados por Spring.
     * @return ResponseEntity con una página de CustomerDto.
     */
    @GetMapping
    public ResponseEntity<Page<CustomerDto>> getCustomers(
            @RequestParam(required = false) String email,
            Pageable pageable) {
        // Obtener la página de entidades Customer
        Page<Customer> customerPage = customerService.getAllCustomers(email, pageable);
        // Convertir la Page<Customer> a una Page<CustomerDto>
        Page<CustomerDto> customerDtoPage = customerPage.map(customerMapper::toCustomerDto);
        return new ResponseEntity<>(customerDtoPage, HttpStatus.OK);
    }

    //Obtener customers por id
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        CustomerDto customerDto = customerMapper.toCustomerDto(customer);
        return new ResponseEntity<>(customerDto, HttpStatus.OK);
    }
    

    //Crear customer 
    @PostMapping
    //! @Valid aplica las validaciones definidas en CustomerCreateDto
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerCreateDto customerCreateDto) {
        // Mapear el DTO a las dos entidades por separado
        Customer customer = customerMapper.toCustomer(customerCreateDto);
        Address address = addressMapper.toAddress(customerCreateDto.getAddress());
        
        // Llamar al servicio con ambas entidades
        Customer createdCustomer = customerService.createCustomer(customer, address);
        
        // Mapear el resultado para la respuesta
        CustomerDto responseDto = customerMapper.toCustomerDto(createdCustomer);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

       
    //Crear dirección para un customer 
    @PostMapping("/{customerId}/addresses")
    public ResponseEntity<AddressDto> createAddress(
            @PathVariable Long customerId,
            @Valid @RequestBody AddressCreateDto addressCreateDto) {
        Address newAddress = addressMapper.toAddress(addressCreateDto);
        Address savedAddress = customerService.addAddressToCustomer(customerId, newAddress);
        AddressDto responseDto = addressMapper.toAddressDto(savedAddress);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    

    //Actualizar customer 
    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerDto> updateCustomer
            (@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateDto customerUpdateDto) {
        Customer customerToUpdate = customerMapper.toCustomer(customerUpdateDto);
        Customer customerUpdated = customerService.updateCustomer(customerId, customerToUpdate);
        CustomerDto responseDto = customerMapper.toCustomerDto(customerUpdated);

        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
    

    // Marcar dirección como predeterminada
    @PutMapping("/{customerId}/addresses/{addressId}/default")
    public ResponseEntity<AddressDto> setDefaultAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId) {
        
        Address newDefaultAddress = customerService.setDefaultAddress(customerId, addressId);

        AddressDto addressDto = addressMapper.toAddressDto(newDefaultAddress);
        
        return new ResponseEntity<>(addressDto, HttpStatus.OK);
    }
    

    //Eliminar customer
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deleteCustomerById(@PathVariable Long customerId) {
        customerService.deleteById(customerId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
