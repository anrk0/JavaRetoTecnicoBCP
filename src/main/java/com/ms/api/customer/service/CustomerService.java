package com.ms.api.customer.service;

import com.ms.api.customer.dto.CustomerRequest;
import com.ms.api.customer.dto.CustomerResponse;
import java.util.List;

public interface CustomerService {

    CustomerResponse crearCustomer(CustomerRequest request, String consumerId, String traceparent, String deviceType, String deviceId);
    List<CustomerResponse> listCustomers();

}