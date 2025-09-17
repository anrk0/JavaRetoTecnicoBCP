package com.ms.api.customer.repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;
import com.ms.api.customer.model.Customer;
import org.springframework.stereotype.Repository;

import java.util.Arrays;

@Repository
public interface CustomerRepository extends CosmosRepository<Customer, String> {
    Customer save(Customer c);

    Arrays findAll();
    // Los métodos CRUD básicos ya están disponibles
}
