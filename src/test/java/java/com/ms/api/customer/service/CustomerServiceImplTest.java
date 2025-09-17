package com.ms.api.customer.service;

import com.ms.api.customer.dto.CustomerRequest;
import com.ms.api.customer.dto.CustomerResponse;
import com.ms.api.customer.dto.EventoAnalytics;
import com.ms.api.customer.event.EventHubProducer;
import com.ms.api.customer.model.Customer;
import com.ms.api.customer.repository.CustomerRepository;
import com.ms.api.customer.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceImplTest {

    @Mock
    private CustomerRepository repo;

    @Mock
    private EventHubProducer producer;

    @InjectMocks
    private CustomerServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrearCustomer() throws Exception {
        // Datos de entrada
        CustomerRequest request = new CustomerRequest();
        request.setNombre("Juan");
        request.setApellidoPaterno("Perez");
        request.setApellidoMaterno(null); // caso nulo

        // Simular guardado en repo
        Customer saved = new Customer();
        saved.setId("123");
        saved.setNombre("Juan");
        saved.setApellidoPaterno("Perez");
        saved.setApellidoMaterno("");
        saved.setFechaCreacion(OffsetDateTime.now());
        saved.setEstado(true);

        when(repo.save(any(Customer.class))).thenReturn(saved);

        // Llamada al método
        String consumerId = "consumer1";
        String traceparent = "00-abcdef1234567890-0000000000000000-01";
        String deviceType = "mobile";
        String deviceId = "device123";

        CustomerResponse response = service.crearCustomer(request, consumerId, traceparent, deviceType, deviceId);

        // Verificaciones
        assertNotNull(response);
        assertEquals("123", response.getId());
        assertEquals("Juan Perez ", response.getNombreCompleto());

        // Verificar que se envió un evento al EventHub
        ArgumentCaptor<EventoAnalytics> captor = ArgumentCaptor.forClass(EventoAnalytics.class);
        verify(producer, times(1)).sendEvent(captor.capture());
        EventoAnalytics evento = captor.getValue();
        assertEquals("consumer1", evento.getApplicationId());
        assertEquals("123", evento.getCustomerId());
        assertNotNull(evento.getTraceId());
    }

    @Test
    void testListCustomers() {
        Customer c1 = new Customer();
        c1.setId("1");
        c1.setNombre("Ana");
        c1.setApellidoPaterno("Lopez");
        c1.setApellidoMaterno("Gomez");

        Customer c2 = new Customer();
        c2.setId("2");
        c2.setNombre("Luis");
        c2.setApellidoPaterno("Martinez");
        c2.setApellidoMaterno("Diaz");

        when(repo.findAll()).thenReturn((Arrays) Arrays.asList(c1, c2));

        List<CustomerResponse> list = service.listCustomers();

        assertEquals(2, list.size());
        assertEquals("Ana Lopez Gomez", list.get(0).getNombreCompleto());
        assertEquals("Luis Martinez Diaz", list.get(1).getNombreCompleto());
    }
}
