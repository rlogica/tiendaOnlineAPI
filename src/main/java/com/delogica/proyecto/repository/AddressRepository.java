package com.delogica.proyecto.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.delogica.proyecto.domain.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long>{
    
}
