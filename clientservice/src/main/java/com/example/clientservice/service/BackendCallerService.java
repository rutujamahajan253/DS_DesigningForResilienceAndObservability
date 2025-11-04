package com.example.clientservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class BackendCallerService {
    private static final Logger logger = LoggerFactory.getLogger(BackendCallerService.class);

    @Autowired
    private RestTemplate restTemplate;

    // Use Kubernetes service DNS name `backendservice` on port 80 (ClusterIP service)
    private final String backendUrl = "http://backendservice/process";

    public String callBackendOnce() {
        try {
            ResponseEntity<String> resp = restTemplate.getForEntity(backendUrl, String.class);
            logger.info("Call result - status: {}, body: {}", resp.getStatusCodeValue(), resp.getBody());
            return "OK: " + resp.getStatusCodeValue() + " - " + resp.getBody();
        } catch (RestClientException e) {
            logger.error("Call failed: {}", e.toString());
            return "ERROR: " + e.toString();
        }
    }
}