package com.example.clientservice.service;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;


import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/*
//Part A version without resilience4j
@Service
public class BackendCallerService {

    private static final Logger logger = LoggerFactory.getLogger(BackendCallerService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BACKEND_URL = "http://backendservice:8080/process";

    public String callBackend() {
        try {
            String response = restTemplate.getForObject(BACKEND_URL, String.class);
            logger.info("Backend responded successfully: {}", response);
            return response;
        } catch (Exception ex) {
            logger.error("Backend call failed (no resilience): {}", ex.getMessage());
            throw new RuntimeException("Backend call failed: " + ex.getMessage());
        }
    }
}
*/

// Part B version with resilience4j
@Service
public class BackendCallerService {
    private static final Logger log = LoggerFactory.getLogger(BackendCallerService.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public BackendCallerService(RestTemplate restTemplate,
                                @Value("${backend.baseUrl:http://backendservice:8080/process}") String backendBaseUrl,
                                @Qualifier("backendServiceCB") CircuitBreaker backendCircuitBreaker,
                                @Qualifier("backendServiceRetry") Retry backendRetry) {
        this.restTemplate = restTemplate;
        this.baseUrl = backendBaseUrl;
        this.circuitBreaker = backendCircuitBreaker;
        this.retry = backendRetry;
        log.info("Using backend URL: {}", baseUrl);
    }

    @PostConstruct
    public void logConfig() {
        log.info("BackendCallerService using BACKEND_BASEURL={}", baseUrl);
    }

    public String callBackend() {
        Supplier<String> supplier = () -> {
            try {
                ResponseEntity<String> resp = restTemplate.getForEntity(baseUrl, String.class);
                int status = resp.getStatusCode().value();
                if (status >= 500) {
                    throw new RuntimeException("Server error " + status);
                }
                log.info("Call succeeded with status {} and body {}", status, resp.getBody());
                return "OK: " + status + " " + resp.getBody();
            } catch (HttpStatusCodeException ex) {
                log.warn("Call failed with HTTP {} ; body={}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
                throw new RuntimeException(ex);
            } catch (Exception ex) {
                log.warn("Call failed - will trigger retry/circuit-breaker: {}", ex.toString());
                throw new RuntimeException(ex);
            }
        };

        Supplier<String> decorated = CircuitBreaker
                .decorateSupplier(circuitBreaker, Retry.decorateSupplier(retry, supplier));

        try {
            return decorated.get();
        } catch (CallNotPermittedException ex) {
            log.error("Fallback triggered (circuit open): {}", ex.toString());
            return "FALLBACK: backend unavailable";
        } catch (Exception ex) {
            log.error("Fallback triggered: {}", ex.toString());
            return "FALLBACK: backend unavailable";
        }
    }

    public CompletableFuture<String> callBackendAsync() {
        return CompletableFuture.supplyAsync(this::callBackend);
    }
}