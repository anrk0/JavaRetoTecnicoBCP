package com.ms.api.customer.event;

import com.azure.messaging.eventhubs.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class EventHubProducer {
    private final EventHubProducerAsyncClient producer;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Logger log = LoggerFactory.getLogger(EventHubProducer.class);

    public EventHubProducer(EventHubProducerAsyncClient producer) {
        this.producer = producer;
    }

    @Async
    public void sendEvent(Object payload) {
        try {
            String json = mapper.writeValueAsString(payload);
            log.info("Analytics event JSON (to be sent & logged): {}", json);

            EventData eventData = new EventData(json.getBytes(StandardCharsets.UTF_8));
            // send batch (single event)
            producer.createBatch()
                    .flatMap(batch -> {
                        batch.tryAdd(eventData);
                        return producer.send(batch);
                    })
                    .doOnSuccess(aVoid -> log.info("Event sent to Event Hub"))
                    .doOnError(err -> log.error("Error sending to Event Hub", err))
                    .subscribe(); // fire-and-forget (reactive)
        } catch (Exception e) {
            log.error("Error serializing event", e);
        }
    }
}
