package com.ms.api.customer.controller;

import com.ms.api.customer.dto.CustomerRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.ms.api.customer.dto.CustomerResponse;
import com.ms.api.customer.service.CustomerService;
import com.ms.api.customer.model.RequestHeadersInfo;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

//    public CustomerController(CustomerService service) {
//        this.service = service;
//    }

    @PostMapping
    public ResponseEntity<CustomerResponse> crearCliente(
            @RequestHeader(value = "consumerId", required = true) String consumerId,
            @RequestHeader(value = "traceparent", required = false) String traceparent,
            @RequestHeader(value = "deviceType", required = true) String deviceType,
            @RequestHeader(value = "deviceId", required = true) String deviceId,
            @Valid @RequestBody CustomerRequest request
    ) {
        // Validar valores permitidos para deviceType (IOS or AND)
        if (!"IOS".equalsIgnoreCase(deviceType) && !"AND".equalsIgnoreCase(deviceType)) {
            return ResponseEntity.badRequest().header(HttpHeaders.WARNING, "deviceType must be IOS or AND").build();
        }

        CustomerResponse resp = service.crearCustomer(request, consumerId, traceparent, deviceType, deviceId);
        return ResponseEntity.status(201).body(resp);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> listarClientes(
            @RequestHeader(value = "consumerId", required = false) String consumerId,
            @RequestHeader(value = "traceparent", required = false) String traceparent,
            @RequestHeader(value = "deviceType", required = false) String deviceType,
            @RequestHeader(value = "deviceId", required = false) String deviceId
    ) {
        // no exigen headers, pero podrían venir
        return ResponseEntity.ok(service.listCustomers());
    }
}