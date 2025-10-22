package com.delogica.proyecto.service;

import com.delogica.proyecto.domain.Address;
import com.delogica.proyecto.domain.Customer;
import com.delogica.proyecto.domain.OrderStatus;
import com.delogica.proyecto.domain.Product;
import com.delogica.proyecto.exception.BusinessRuleException;
import com.delogica.proyecto.exception.ResourceNotFoundException;
import com.delogica.proyecto.mapper.CustomerMapper;
import com.delogica.proyecto.repository.AddressRepository;
import com.delogica.proyecto.repository.CustomerRepository;
import com.delogica.proyecto.repository.OrderRepository;
import com.delogica.proyecto.repository.Specification.CustomerSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para CustomerService.
 * Aislamos el servicio y "mockeamos" todas sus dependencias.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    // Mocks
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CustomerSpecification customerSpecification;
    @Mock
    private CustomerMapper customerMapper;

    // Instancia bajo prueba
    @InjectMocks
    private CustomerService customerService;

    @Test
    @DisplayName("Debería encontrar y devolver una página de clientes")
    void findAll_Success() {
        // --- 1. Arrange ---
        Pageable pageable = Pageable.unpaged();
        Page<Customer> customerPage = new PageImpl<>(List.of(new Customer()), pageable, 1);
        
        when(customerSpecification.findByCriteria(any())).thenReturn(Specification.where(null));
        when(customerRepository.findAll(ArgumentMatchers.<Specification<Customer>>any(), any(Pageable.class)))
            .thenReturn(customerPage);
        // --- 2. Act ---
        Page<Customer> result = customerService.findAll(null, pageable);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Debería crear un cliente y su primera dirección por defecto")
    void createCustomer_Success() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setEmail("test@example.com");
        Address address = new Address();
        address.setLine1("Calle Falsa 123");
        
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(addressRepository.save(any(Address.class))).thenReturn(address);

        // --- 2. Act ---
        Customer result = customerService.createCustomer(customer, address);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        assertThat(address.isDefault()).isTrue(); // Verifica que la dirección se marcó como predeterminada
        assertThat(address.getCustomer()).isEqualTo(customer); // Verifica la relación
        verify(customerRepository, times(1)).save(customer);
        verify(addressRepository, times(1)).save(address);
    }
    
    @Test
    @DisplayName("Debería lanzar excepción si el email ya existe al crear cliente")
    void createCustomer_ShouldThrowException_WhenEmailExists() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setEmail("test@example.com");
        Address address = new Address();
        
        when(customerRepository.existsByEmail("test@example.com")).thenReturn(true);

        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> customerService.createCustomer(customer, address))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("El email ya está registrado");
            
        verify(customerRepository, never()).save(any());
        verify(addressRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Debería actualizar un cliente exitosamente")
    void updateCustomer_Success() {
        // --- 1. Arrange ---
        Customer existingCustomer = new Customer();
        existingCustomer.setId(1L);
        existingCustomer.setEmail("viejo@example.com");
        
        Customer customerWithUpdates = new Customer();
        customerWithUpdates.setEmail("nuevo@example.com");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.existsByEmail("nuevo@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(existingCustomer);

        // --- 2. Act ---
        Customer result = customerService.updateCustomer(1L, customerWithUpdates);

        // --- 3. Assert ---
        assertThat(result).isNotNull();
        // Verificar que el mapper fue llamado para fusionar
        verify(customerMapper, times(1)).updateCustomerFromEntity(customerWithUpdates, existingCustomer);
        verify(customerRepository, times(1)).save(existingCustomer);
    }
    
    @Test
    @DisplayName("Debería lanzar excepción si el nuevo email ya está en uso por otro cliente")
    void updateCustomer_ShouldThrowException_WhenEmailInUse() {
        // --- 1. Arrange ---
        Customer existingCustomer = new Customer();
        existingCustomer.setId(1L);
        existingCustomer.setEmail("viejo@example.com");
        
        Customer customerWithUpdates = new Customer();
        customerWithUpdates.setEmail("nuevo@example.com"); // Email que ya existe

        when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.existsByEmail("nuevo@example.com")).thenReturn(true);

        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> customerService.updateCustomer(1L, customerWithUpdates))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("El email ya está registrado");
            
        verify(customerRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Debería eliminar un cliente que no tiene pedidos activos")
    void deleteCustomerById_Success_WhenNoActiveOrders() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setId(1L);
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        // Simular que no hay pedidos activos (CREATED o PAID)
        when(orderRepository.existsByCustomerIdAndStatusIn(eq(1L), anyList())).thenReturn(false);
        
        // --- 2. Act ---
        customerService.deleteById(1L);
        
        // --- 3. Assert ---
        // Verificar que se llamó al método delete
        verify(customerRepository, times(1)).delete(customer);
    }
    
    @Test
    @DisplayName("Debería lanzar excepción al eliminar cliente si tiene pedidos activos")
    void deleteCustomerById_ShouldThrowException_WhenActiveOrdersExist() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setId(1L);
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        // Simular que SÍ hay pedidos activos
        when(orderRepository.existsByCustomerIdAndStatusIn(eq(1L), anyList())).thenReturn(true);
        
        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> customerService.deleteById(1L))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("porque tiene pedidos activos");
            
        verify(customerRepository, never()).delete(any(Customer.class));
    }

    @Test
    @DisplayName("Debería validar exitosamente si la dirección pertenece al cliente")
    void checkAddressBelongsToCustomer_Success() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setId(1L);
        Address address = new Address();
        address.setId(10L);
        address.setCustomer(customer); // La dirección pertenece al cliente
        
        when(addressRepository.findByIdAndCustomerId(10L, 1L)).thenReturn(Optional.of(address));
        
        // --- 2. Act ---
        Address result = customerService.findAddressByIdAndCustomer(1L, 10L);
        
        // --- 3. Assert ---
        assertThat(result).isEqualTo(address);
    }
    
    @Test
    @DisplayName("Debería lanzar excepción si la dirección no pertenece al cliente")
    void checkAddressBelongsToCustomer_ShouldThrowException_OnMismatch() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setId(1L); // El cliente que hace el pedido
        
        Customer otherCustomer = new Customer();
        otherCustomer.setId(2L); // El dueño de la dirección
        
        Address address = new Address();
        address.setId(10L);
        address.setCustomer(otherCustomer); // La dirección pertenece a OTRO cliente
        
        when(addressRepository.findByIdAndCustomerId(10L, 1L)).thenReturn(Optional.empty());
        
        // --- 2. Act & 3. Assert ---
        assertThatThrownBy(() -> customerService.findAddressByIdAndCustomer(1L, 10L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Dirección con id: 10 no pertenece al cliente con id: 1");
    }
    
    @Test
    @DisplayName("Debería añadir una nueva dirección y desmarcar la antigua predeterminada")
    void addAddressToCustomer_ShouldSetNewDefault() {
        // --- 1. Arrange ---
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setAddresses(new ArrayList<>()); // Inicializar la lista
        
        Address oldDefault = new Address();
        oldDefault.setDefault(true); // La dirección antigua
        customer.getAddresses().add(oldDefault);
        
        Address newAddress = new Address();
        newAddress.setDefault(true); // La nueva dirección que queremos añadir
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(addressRepository.save(any(Address.class))).thenReturn(newAddress);
        
        // --- 2. Act ---
        customerService.addAddressToCustomer(1L, newAddress);
        
        // --- 3. Assert ---
        assertThat(oldDefault.isDefault()).isFalse(); // La antigua debe ser false
        assertThat(newAddress.isDefault()).isTrue(); // La nueva es true
        assertThat(newAddress.getCustomer()).isEqualTo(customer); // Se asignó el cliente
        verify(addressRepository, times(1)).save(newAddress);
    }
}
