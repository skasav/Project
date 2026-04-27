package com.credit.bureau.customer.service;

import com.credit.bureau.commons.exception.CustomerNotFoundException;
import com.credit.bureau.commons.exception.InvalidCustomerException;
import com.credit.bureau.customer.dto.CreateCustomerRequestDTO;
import com.credit.bureau.customer.dto.CustomerResponseDTO;
import com.credit.bureau.customer.entity.Customer;
import com.credit.bureau.customer.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public CustomerResponseDTO registerCustomer(CreateCustomerRequestDTO requestDTO) {
        log.info("Registering customer with email: {}", requestDTO.getEmail());

        // Check if customer already exists
        if (customerRepository.findByEmail(requestDTO.getEmail()).isPresent()) {
            throw new InvalidCustomerException("Customer with this email already exists");
        }

        if (customerRepository.findByPan(requestDTO.getPan()).isPresent()) {
            throw new InvalidCustomerException("Customer with this PAN already exists");
        }

        if (customerRepository.findByAadhaar(requestDTO.getAadhaar()).isPresent()) {
            throw new InvalidCustomerException("Customer with this Aadhaar already exists");
        }

        Customer customer = Customer.builder()
                .email(requestDTO.getEmail())
                .firstName(requestDTO.getFirstName())
                .lastName(requestDTO.getLastName())
                .phone(requestDTO.getPhone())
                .dateOfBirth(requestDTO.getDateOfBirth())
                .address(requestDTO.getAddress())
                .city(requestDTO.getCity())
                .state(requestDTO.getState())
                .zipCode(requestDTO.getZipCode())
                .pan(requestDTO.getPan())
                .aadhaar(requestDTO.getAadhaar())
                .build();

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer registered successfully with ID: {}", savedCustomer.getId());

        return mapToResponseDTO(savedCustomer);
    }

    public CustomerResponseDTO getCustomerById(Long customerId) {
        log.info("Fetching customer with ID: {}", customerId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
        return mapToResponseDTO(customer);
    }

    public List<CustomerResponseDTO> getAllCustomers() {
        log.info("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public CustomerResponseDTO updateCustomerStatus(Long customerId, String status) {
        log.info("Updating customer {} status to {}", customerId, status);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        try {
            customer.setStatus(Customer.CustomerStatus.valueOf(status.toUpperCase()));
            Customer updatedCustomer = customerRepository.save(customer);
            return mapToResponseDTO(updatedCustomer);
        } catch (IllegalArgumentException e) {
            throw new InvalidCustomerException("Invalid customer status: " + status);
        }
    }

    private CustomerResponseDTO mapToResponseDTO(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .email(customer.getEmail())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .phone(customer.getPhone())
                .dateOfBirth(customer.getDateOfBirth())
                .address(customer.getAddress())
                .city(customer.getCity())
                .state(customer.getState())
                .zipCode(customer.getZipCode())
                .status(customer.getStatus().toString())
                .onboardingDate(customer.getOnboardingDate())
                .lastUpdated(customer.getLastUpdated())
                .build();
    }
}

