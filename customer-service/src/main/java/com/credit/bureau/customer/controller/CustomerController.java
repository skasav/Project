package com.credit.bureau.customer.controller;

import com.credit.bureau.commons.dto.ApiResponseDTO;
import com.credit.bureau.customer.dto.CreateCustomerRequestDTO;
import com.credit.bureau.customer.dto.CustomerResponseDTO;
import com.credit.bureau.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
@Validated
@Tag(name = "Customer Management", description = "APIs for customer registration and management")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    @Operation(summary = "Register a new customer", description = "Creates a new customer with KYC details")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> registerCustomer(
            @Valid @RequestBody CreateCustomerRequestDTO requestDTO) {
        log.info("Register customer request received for email: {}", requestDTO.getEmail());

        CustomerResponseDTO customerDTO = customerService.registerCustomer(requestDTO);

        ApiResponseDTO<CustomerResponseDTO> response = ApiResponseDTO.<CustomerResponseDTO>builder()
                .success(true)
                .message("Customer registered successfully")
                .data(customerDTO)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer details", description = "Retrieves customer information by ID")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> getCustomer(
            @PathVariable Long customerId) {
        log.info("Get customer request for ID: {}", customerId);

        CustomerResponseDTO customerDTO = customerService.getCustomerById(customerId);

        ApiResponseDTO<CustomerResponseDTO> response = ApiResponseDTO.<CustomerResponseDTO>builder()
                .success(true)
                .message("Customer retrieved successfully")
                .data(customerDTO)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieves all registered customers")
    public ResponseEntity<ApiResponseDTO<List<CustomerResponseDTO>>> getAllCustomers() {
        log.info("Get all customers request");

        List<CustomerResponseDTO> customers = customerService.getAllCustomers();

        ApiResponseDTO<List<CustomerResponseDTO>> response = ApiResponseDTO.<List<CustomerResponseDTO>>builder()
                .success(true)
                .message("Customers retrieved successfully")
                .data(customers)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerId}/status/{status}")
    @Operation(summary = "Update customer status", description = "Updates the status of a customer (ACTIVE, INACTIVE, SUSPENDED, CLOSED)")
    public ResponseEntity<ApiResponseDTO<CustomerResponseDTO>> updateCustomerStatus(
            @PathVariable Long customerId,
            @PathVariable String status) {
        log.info("Update customer {} status to {}", customerId, status);

        CustomerResponseDTO customerDTO = customerService.updateCustomerStatus(customerId, status);

        ApiResponseDTO<CustomerResponseDTO> response = ApiResponseDTO.<CustomerResponseDTO>builder()
                .success(true)
                .message("Customer status updated successfully")
                .data(customerDTO)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Service health check endpoint")
    public ResponseEntity<ApiResponseDTO<String>> health() {
        ApiResponseDTO<String> response = ApiResponseDTO.<String>builder()
                .success(true)
                .message("Customer Service is healthy")
                .data("OK")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return ResponseEntity.ok(response);
    }
}

