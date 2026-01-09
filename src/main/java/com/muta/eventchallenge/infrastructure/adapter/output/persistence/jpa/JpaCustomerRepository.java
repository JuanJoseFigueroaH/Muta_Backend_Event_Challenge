package com.muta.eventchallenge.infrastructure.adapter.output.persistence.jpa;

import com.muta.eventchallenge.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaCustomerRepository extends JpaRepository<Customer, Long> {
}
