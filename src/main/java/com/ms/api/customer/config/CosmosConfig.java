package com.ms.api.customer.config;


import com.azure.messaging.eventhubs.EventHubProducerAsyncClient;
import com.azure.messaging.eventhubs.EventHubClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

public class CosmosConfig {
    @Value("${azure.eventhub.connection-string}")
    private String eventHubConnectionString;

    @Value("${azure.eventhub.event-hub-name}")
    private String eventHubName;

    @Bean
    public EventHubProducerAsyncClient eventHubProducerAsyncClient() {
        return new EventHubClientBuilder()
                .connectionString(eventHubConnectionString, eventHubName)
                .buildAsyncProducerClient();
    }
}
