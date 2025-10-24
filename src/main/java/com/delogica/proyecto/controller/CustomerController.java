package com.delogica.proyecto.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${spring.basePath}/customers")
@Tag(name = "Clientes y Direcciones", description = "API para la gestión de clientes y sus direcciones")
public class CustomerController {

     private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final AddressMapper addressMapper;

    public CustomerController(CustomerService customerService, CustomerMapper customerMapper, AddressMapper addressMapper){
        this.customerService = customerService;
        this.customerMapper = customerMapper;
        this.addressMapper = addressMapper;
    }

    @Operation(summary = "Obtener lista paginada de clientes",
               description = "Devuelve una lista paginada de clientes, permitiendo filtrar por email (parcial, case-insensitive).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = Page.class)))
    })
    @GetMapping
    public ResponseEntity<Page<CustomerDto>> getCustomers(
            @RequestParam(required = false) String email,
            Pageable pageable) {
        log.info("CustomerController.getCustomers - INICIO");
        // Obtener la página de entidades Customer
        Page<Customer> customerPage = customerService.findAll(email, pageable);
        // Convertir la Page<Customer> a una Page<CustomerDto>
        Page<CustomerDto> customerDtoPage = customerPage.map(customerMapper::toCustomerDto);
        log.info("CustomerController.getCustomers - FIN");
        return new ResponseEntity<>(customerDtoPage, HttpStatus.OK);
    }

    @Operation(summary = "Obtener un cliente por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = CustomerDto.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long customerId) {
        log.info("CustomerController.getCustomerById - INICIO");
        Customer customer = customerService.findById(customerId);
        CustomerDto customerDto = customerMapper.toCustomerDto(customer);
        log.info("CustomerController.getCustomerById - FIN");
        return new ResponseEntity<>(customerDto, HttpStatus.OK);
    }
    

    @Operation(summary = "Crear un nuevo cliente",
               description = "Crea un nuevo cliente junto con su primera dirección, que se marcará como predeterminada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = CustomerDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos (fallo de validación)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto, el email proporcionado ya existe",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PostMapping
    //! @Valid aplica las validaciones definidas en CustomerCreateDto
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerCreateDto customerCreateDto) {
        log.info("CustomerController.createCustomer - INICIO");
        // Mapear el DTO a las dos entidades por separado
        Customer customer = customerMapper.toCustomer(customerCreateDto);
        Address address = addressMapper.toAddress(customerCreateDto.getAddress());
        
        // Llamar al servicio con ambas entidades
        Customer createdCustomer = customerService.createCustomer(customer, address);
        
        // Mapear el resultado para la respuesta
        CustomerDto responseDto = customerMapper.toCustomerDto(createdCustomer);
        log.info("CustomerController.createCustomer - FIN");
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

       
    @Operation(summary = "Añadir una nueva dirección a un cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Dirección añadida exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = AddressDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PostMapping("/{customerId}/addresses")
    public ResponseEntity<AddressDto> createAddress(
            @PathVariable Long customerId,
            @Valid @RequestBody AddressCreateDto addressCreateDto) {
        log.info("CustomerController.createAddress - INICIO");
        Address newAddress = addressMapper.toAddress(addressCreateDto);
        Address savedAddress = customerService.addAddressToCustomer(customerId, newAddress);
        AddressDto responseDto = addressMapper.toAddressDto(savedAddress);
        log.info("CustomerController.createAddress - FIN");
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    

    @Operation(summary = "Actualizar un cliente existente",
               description = "Actualiza los campos proporcionados (nombre, email, teléfono) de un cliente. Los campos no incluidos no se modificarán.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = CustomerDto.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto, el nuevo email ya está en uso por otro cliente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerDto> updateCustomer
            (@PathVariable Long customerId,
            @Valid @RequestBody CustomerUpdateDto customerUpdateDto) {
        log.info("CustomerController.updateCustomer - INICIO");
        Customer customerToUpdate = customerMapper.toCustomer(customerUpdateDto);
        Customer customerUpdated = customerService.updateCustomer(customerId, customerToUpdate);
        CustomerDto responseDto = customerMapper.toCustomerDto(customerUpdated);

        log.info("CustomerController.updateCustomer - FIN");
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
    

    @Operation(summary = "Marcar una dirección como predeterminada",
               description = "Establece una dirección específica como la predeterminada para el cliente, desmarcando automáticamente la anterior.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dirección marcada como predeterminada exitosamente",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = AddressDto.class))),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada (o no pertenece al cliente)",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @PutMapping("/{customerId}/addresses/{addressId}/default")
    public ResponseEntity<AddressDto> setDefaultAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId) {
        log.info("CustomerController.setDefaultAddress - INICIO");
        Address newDefaultAddress = customerService.setDefaultAddress(customerId, addressId);

        AddressDto addressDto = addressMapper.toAddressDto(newDefaultAddress);
        
        log.info("CustomerController.setDefaultAddress - FIN");
        return new ResponseEntity<>(addressDto, HttpStatus.OK);
    }
    

    @Operation(summary = "Eliminar un cliente",
               description = "Elimina un cliente y sus direcciones asociadas (en cascada). Falla si el cliente tiene algún pedido asociado (activo o finalizado).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto, el cliente tiene pedidos asociados",
                         content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                           schema = @Schema(implementation = com.delogica.proyecto.exception.ApiError.class)))
    })
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deleteCustomerById(@PathVariable Long customerId) {
        log.info("CustomerController.deleteCustomerById - INICIO");
        customerService.deleteById(customerId);
        log.info("CustomerController.deleteCustomerById - FIN");
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
