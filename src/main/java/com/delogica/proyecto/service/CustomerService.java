package com.delogica.proyecto.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.mapper.CustomerMapper;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.Specification.CustomerSpecification;

@Service
public class CustomerService {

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
        Specification<Customer> spec = customerSpecification.findByCriteria(email);
        return customerRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        // findById devuelve un Optional<Customer>
        // Si no lo encuentra, orElseThrow lanza la excepción indicada
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    // Verificar si una dirección pertenece a un cliente
    @Transactional(readOnly = true)
    public Address findAddressByIdAndCustomer(Long customerId, Long addressId) {
        return addressRepository.findByIdAndCustomerId(addressId, customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Dirección con id: " + addressId + " no pertenece al cliente con id: " + customerId));
    }

    @Transactional // Para operaciones de escritura en la base de datos
    public Customer createCustomer(Customer customer, Address firstAddress) {
        //Validar que el email no exista ya en la base de datos
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new BusinessRuleException("El email ya está registrado: " + customer.getEmail());
        }

        // Guardar el cliente para que obtenga un ID
        Customer savedCustomer = customerRepository.save(customer);

        // Establecer que la primera dirección SIEMPRE es la predeterminada
        firstAddress.setDefault(true);
        
        // Establecer la relación bidireccional
        firstAddress.setCustomer(savedCustomer);
        savedCustomer.getAddresses().add(firstAddress);
        
        // Guardar la dirección
        addressRepository.save(firstAddress);

        return savedCustomer;
    }

    // Añade una nueva dirección a un cliente existente.
    @Transactional
    public Address addAddressToCustomer(Long customerId, Address newAddress) {
        // Buscar el cliente. Si no existe, getCustomerById lanzará ResourceNotFoundException
        Customer customer = findById(customerId);

        // Si la nueva dirección es la por defecto, desmarcar cualquier otra que lo fuera previamente.
        if (newAddress.isDefault()) {
            customer.getAddresses().stream()
                    .filter(Address::isDefault)
                    .findFirst()
                    .ifPresent(oldDefault -> oldDefault.setDefault(false));
        }

        // Establecer la relación bidireccional
        newAddress.setCustomer(customer);
        customer.getAddresses().add(newAddress);

        // Guardar la nueva dirección. Gracias a la cascada, también se actualizaría el cliente.
        return addressRepository.save(newAddress);
    }

    //Actualiza un cliente existente
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        // Obtener el cliente a actualizar
        Customer existingCustomer = findById(id);

        // Validar que el nuevo email no esté en uso por otro cliente
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new BusinessRuleException("El email ya está registrado: " + customer.getEmail());
        }

        // Actualizar solo los campos proporcionados (no nulos)
        customerMapper.updateCustomerFromEntity(customer, existingCustomer);

        return customerRepository.save(existingCustomer);
    }

    // Marca una dirección como predeterminada para un cliente
    @Transactional
    public Address setDefaultAddress(Long customerId, Long addressId) {
        Customer customer = findById(customerId);

        Address addressToSetDefault = customer.getAddresses().stream()
                .filter(address -> address.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId + " for customer id: " + customerId));

        // Desmarcar la dirección que actualmente es la predeterminada
        customer.getAddresses().stream()
                .filter(Address::isDefault)
                .findFirst()
                .ifPresent(oldDefault -> oldDefault.setDefault(false));

        // Marcar la nueva dirección como predeterminada
        addressToSetDefault.setDefault(true);

        return addressRepository.save(addressToSetDefault);
    }

    // Elimina un cliente por su ID
    @Transactional
    public void deleteById(Long customerId) {
        Customer customer = findById(customerId); // Esto ya lanza Not Found si no existe.
        
        // Definir los estados de los pedidos que bloquean el borrado.
         List<OrderStatus> activeStatuses = List.of(OrderStatus.CREATED, OrderStatus.PAID);
        
         //! Verificar si el cliente tiene pedidos asociados
        if (orderRepository.existsByCustomerIdAndStatusIn(customerId, activeStatuses)) {
            // Si existen pedidos, se lanza una excepción y la transacción se detiene.
            throw new BusinessRuleException("No se puede eliminar el cliente con id " 
                + customerId + " porque tiene pedidos activos (en estado CREADO o PAGADO).");
        }

        //Si la verificación pasa, se procede con el borrado.
        customerRepository.delete(customer);
    }
}
