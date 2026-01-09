package com.example.voteservice.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class EventPublisher {
    private final RestTemplate rest;
    private final String auditUrl;
    private final String fraudUrl;

    public EventPublisher(@Value("${services.audit.url:http://audit-service:8091/api/v1/audit/logs}") String auditUrl,
                          @Value("${services.fraud.url:http://fraud-service:8090/api/v1/fraud/events}") String fraudUrl) {
        this.rest = new RestTemplate();
        this.auditUrl = auditUrl;
        this.fraudUrl = fraudUrl;
    }

    public void publishToAudit(Map<String, Object> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            rest.postForEntity(auditUrl, new HttpEntity<>(payload, headers), Object.class);
        } catch (Exception ex) {
            System.err.println("[EVENT] failed to publish audit event: " + ex.getMessage());
        }
    }

    public void publishToFraud(Object payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            rest.postForEntity(fraudUrl, new HttpEntity<>(payload, headers), Object.class);
        } catch (Exception ex) {
            System.err.println("[EVENT] failed to publish fraud event: " + ex.getMessage());
        }
    }
}
