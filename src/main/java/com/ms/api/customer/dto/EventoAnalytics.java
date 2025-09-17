package com.ms.api.customer.dto;

import lombok.Data;

@Data
public class EventoAnalytics {
    private String analyticsTraceSource;
    private String applicationId;
    private String channelOperationNumber;
    private String consumerId;
    private String currentDate;
    private String customerId;
    private String region;
    private String statusCode;
    private long timestamp;
    private String traceId;
    private String inbound;
    private String outbound;
    private String transactionCode;
}