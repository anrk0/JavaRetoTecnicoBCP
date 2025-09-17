package com.ms.api.customer.service.impl;

import com.ms.api.customer.dto.CustomerRequest;
import com.ms.api.customer.dto.CustomerResponse;
import com.ms.api.customer.dto.EventoAnalytics;
import com.ms.api.customer.event.EventHubProducer;
import com.ms.api.customer.model.Customer;
import com.ms.api.customer.repository.CustomerRepository;
import com.ms.api.customer.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repo;
    private final EventHubProducer producer;
    private final ObjectMapper mapper = new ObjectMapper();

    public CustomerServiceImpl(CustomerRepository repo, EventHubProducer producer) {
        this.repo = repo;
        this.producer = producer;
    }

    @Override
    @Transactional
    public CustomerResponse crearCustomer(CustomerRequest request, String consumerId, String traceparent, String deviceType, String deviceId) {
        if (request.getApellidoMaterno() == null) {
            request.setApellidoMaterno("");
        }

        Customer c = new Customer();
        c.setNombre(request.getNombre());
        c.setApellidoPaterno(request.getApellidoPaterno());
        c.setApellidoMaterno(request.getApellidoMaterno());
        c.setFechaCreacion(OffsetDateTime.now());
        c.setEstado(true);

        Customer saved = repo.save(c);

        // preparar response
        CustomerResponse resp = new CustomerResponse();
        resp.setId(saved.getId());
        resp.setNombreCompleto(saved.getNombreCompleto());

        // preparar evento analytics
        EventoAnalytics ev = new EventoAnalytics();
        ev.setAnalyticsTraceSource("application-" + consumerId);
        ev.setApplicationId(consumerId);
        ev.setChannelOperationNumber(String.valueOf(System.currentTimeMillis()));
        ev.setConsumerId(consumerId);
        ev.setCurrentDate(saved.getFechaCreacion().toString());
        ev.setCustomerId(saved.getId());
        ev.setRegion("este2"); // obtener vía config si necesitas
        ev.setStatusCode("0000");
        ev.setTimestamp(System.currentTimeMillis());
        // extract traceId from traceparent header if present
        String traceId = extractTraceId(traceparent);
        ev.setTraceId(traceId);
        try {
            ev.setInbound(mapper.writeValueAsString(request));
            ev.setOutbound(mapper.writeValueAsString(resp));
        } catch (Exception ex) {
            ev.setInbound("{}");
            ev.setOutbound("{}");
        }
        ev.setTransactionCode("102"); // código de registro según PDF

        // enviar asíncrono
        producer.sendEvent(ev);

        return resp;
    }

    @Override
    public List<CustomerResponse> listCustomers() {
        Iterable<Customer> customers = (Iterable<Customer>) repo.findAll();
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customers) {
            result.add(new CustomerResponse(
                    c.getId(),
                    c.getNombre() + " " + c.getApellidoPaterno() + " " + c.getApellidoMaterno()
            ));
        }
        return result;
    }

    private String extractTraceId(String traceparent) {
        if (traceparent == null) return null;
        // traceparent format: version-traceid-parentid-flags
        String[] parts = traceparent.split("-");
        if (parts.length >= 2) return parts[1];
        return null;
    }


}