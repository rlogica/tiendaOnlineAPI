package com.delogica.proyecto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.mapper.CustomerMapper;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.Specification.CustomerSpecification;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final CustomerSpecification customerSpecification;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, 
            AddressRepository addressRepository, OrderRepository orderRepository,
            CustomerSpecification customerSpecification, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.customerSpecification = customerSpecification;
        this.customerMapper = customerMapper;
    }
    
    // Obtener todos los clientes, de forma paginada y filtrada por email
    @Transactional(readOnly = true) 
    public Page<Customer> findAll(String email, Pageable pageable) {
        log.info("CustomerService.findAll - INICIO");
        log.debug("Buscando clientes con filtro - Email: '{}'", email);
        Specification<Customer> spec = customerSpecification.findByCriteria(email);
        log.info("CustomerService.findAll - FIN");
        return customerRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        log.info("CustomerService.findById - INICIO");
        log.debug("Buscando cliente con ID: {}", id);
        // findById devuelve un Optional<Customer>
        // Si no lo encuentra, orElseThrow lanza la excepción indicada
        return customerRepository.findById(id).map(customer -> {
                    log.info("CustomerService.findById - FIN");
                    return customer;
                })
                .orElseThrow(() -> {
                    log.error("Cliente no encontrado");
                    return new ResourceNotFoundException("Cliente no encontrado con id: " + id);
            });
    }

    // Verificar si una dirección pertenece a un cliente
    @Transactional(readOnly = true)
    public Address findAddressByIdAndCustomer(Long customerId, Long addressId) {
        log.info("CustomerService.findAddressByIdAndCustomer - INICIO");
        log.debug("Buscando dirección con ID: {} para el cliente con ID: {}", addressId, customerId);
        return addressRepository.findByIdAndCustomerId(addressId, customerId).map(address -> {
                    log.info("CustomerService.findAddressByIdAndCustomer - FIN");
                    return address;
                })
            .orElseThrow(() -> {
                log.error("Dirección no encontrada para el cliente");
                return new ResourceNotFoundException("Dirección con id: " + addressId + " no pertenece al cliente con id: " + customerId);
                });
    }

    @Transactional // Para operaciones de escritura en la base de datos
    public Customer createCustomer(Customer customer, Address firstAddress) {
        log.info("CustomerService.createCustomer - INICIO");
        log.debug("Verificando si el email ya está registrado: {}", customer.getEmail());
        //Validar que el email no exista ya en la base de datos
        if (customerRepository.existsByEmail(customer.getEmail())) {
            log.error("Intento de crear cliente con email duplicado");
            throw new BusinessRuleException("El email ya está registrado: " + customer.getEmail());
        }

        // Guardar el cliente para que obtenga un ID
        Customer savedCustomer = customerRepository.save(customer);
        log.debug("Cliente creado con ID: {}", savedCustomer.getId());

        // Establecer que la primera dirección SIEMPRE es la predeterminada
        firstAddress.setDefault(true);
        log.debug("Estableciendo la primera dirección como predeterminada para el cliente ID: {}", savedCustomer.getId());
        
        // Establecer la relación bidireccional
        firstAddress.setCustomer(savedCustomer);
        savedCustomer.getAddresses().add(firstAddress);
        
        // Guardar la dirección
        addressRepository.save(firstAddress);
        log.debug("Dirección guardada con ID: {}", firstAddress.getId());

        log.info("CustomerService.createCustomer - FIN");
        return savedCustomer;
    }

    // Añade una nueva dirección a un cliente existente.
    @Transactional
    public Address addAddressToCustomer(Long customerId, Address newAddress) {
        log.info("CustomerService.addAddressToCustomer - INICIO");
        // Buscar el cliente. Si no existe, getCustomerById lanzará ResourceNotFoundException
        Customer customer = findById(customerId);

        // Si la nueva dirección es la por defecto, desmarcar cualquier otra que lo fuera previamente.
        if (newAddress.isDefault()) {
            log.debug("Nueva dirección marcada como predeterminada. Desmarcando la anterior si existe.");
            customer.getAddresses().stream()
                    .filter(Address::isDefault)
                    .findFirst()
                    .ifPresent(oldDefault -> oldDefault.setDefault(false));
        }

        // Establecer la relación bidireccional
        newAddress.setCustomer(customer);
        customer.getAddresses().add(newAddress);

        log.info("CustomerService.addAddressToCustomer - FIN");
        // Guardar la nueva dirección. Gracias a la cascada, también se actualizaría el cliente.
        return addressRepository.save(newAddress);
    }

    //Actualiza un cliente existente
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        log.info("CustomerService.updateCustomer - INICIO");
        // Obtener el cliente a actualizar
        Customer existingCustomer = findById(id);

        // Validar que el nuevo email no esté en uso por otro cliente
        if (customerRepository.existsByEmail(customer.getEmail())) {
            log.error("Intento de actualizar cliente con email duplicado");
            throw new BusinessRuleException("El email ya está registrado: " + customer.getEmail());
        }

        // Actualizar solo los campos proporcionados (no nulos)
        customerMapper.updateCustomerFromEntity(customer, existingCustomer);
        log.debug("Cambios aplicados a la entidad en memoria.");

        log.info("CustomerService.updateCustomer - FIN");
        return customerRepository.save(existingCustomer);
    }

    // Marca una dirección como predeterminada para un cliente
    @Transactional
    public Address setDefaultAddress(Long customerId, Long addressId) {
        log.info("CustomerService.setDefaultAddress - INICIO");
        Customer customer = findById(customerId);
        log.debug("Cliente encontrado: {}", customer);

        Address addressToSetDefault = customer.getAddresses().stream()
                .filter(address -> address.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Dirección no encontrada para el cliente");
                    return new ResourceNotFoundException("Dirección no encontrada con id: " + addressId + " para cliente id: " + customerId);
            });

        // Desmarcar la dirección que actualmente es la predeterminada
        customer.getAddresses().stream()
                .filter(Address::isDefault)
                .findFirst()
                .ifPresent(oldDefault -> oldDefault.setDefault(false));
        log.debug("Desmarcada la dirección predeterminada anterior si existía.");

        // Marcar la nueva dirección como predeterminada
        addressToSetDefault.setDefault(true);
        log.debug("Dirección ID: {} marcada como predeterminada.", addressId);

        log.info("CustomerService.setDefaultAddress - FIN");
        return addressRepository.save(addressToSetDefault);
    }

    // Elimina un cliente por su ID
    @Transactional
    public void deleteById(Long customerId) {
        log.info("CustomerService.deleteById - INICIO");
        Customer customer = findById(customerId); // Esto ya lanza Not Found si no existe.

        // Verificar si el cliente tiene CUALQUIER pedido asociado, no solo activos.
         if (orderRepository.existsByCustomerId(customerId)) {
            log.error("Intento de eliminar cliente con pedidos asociados");
            // Si existen pedidos (de cualquier estado), no se puede borrar el cliente
            // porque la cascada fallaría al intentar borrar la dirección.
            throw new BusinessRuleException("No se puede eliminar el cliente con id " 
                + customerId + " porque tiene pedidos asociados.");
        }
        log.info("CustomerService.deleteById - FIN");
        //Si la verificación pasa, se procede con el borrado.
        customerRepository.delete(customer);
    }
}
