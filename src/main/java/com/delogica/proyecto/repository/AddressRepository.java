package com.delogica.proyecto.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long>{
    Optional<Address> findByIdAndCustomerId(Long addressId, Long customerId);
    List<Address> findAllByCustomerId(Long customerId);
}
