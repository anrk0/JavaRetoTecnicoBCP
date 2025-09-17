package com.ms.api.customer.model;

import lombok.Data;

@Data
public class RequestHeadersInfo {
    private String consumerId;
    private String traceparent;
    private String traceId; // extraído de traceparent
    private String deviceType;
    private String deviceId;
    private String region;

    // constructor, getters y setters

    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }

    public String getTraceparent() { return traceparent; }
    public void setTraceparent(String traceparent) { this.traceparent = traceparent; }

    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
}