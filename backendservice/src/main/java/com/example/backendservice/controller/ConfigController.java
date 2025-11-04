package com.example.backendservice.controller;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/config")
public class ConfigController {

    // Shared config in-memory (simple approach)
    public static final AtomicReference<Double> failureRate = new AtomicReference<>(0.0);
    public static final AtomicReference<Integer> statusCode = new AtomicReference<>(500);
    public static final AtomicReference<Integer> delayMs = new AtomicReference<>(0);
    public static final AtomicReference<Double> delayRate = new AtomicReference<>(0.0);

    @PostMapping("/failure")
    public ResponseEntity<?> setFailure(@RequestBody FailureConfig cfg) {
        failureRate.set(cfg.getFailure_rate());
        statusCode.set(cfg.getStatus_code());
        return ResponseEntity.ok().body("failure config updated");
    }

    @PostMapping("/latency")
    public ResponseEntity<?> setLatency(@RequestBody LatencyConfig cfg) {
        delayMs.set(cfg.getDelay_ms());
        delayRate.set(cfg.getDelay_rate());
        return ResponseEntity.ok().body("latency config updated");
    }

    @GetMapping("/dump")
    public ResponseEntity<?> dump() {
        return ResponseEntity.ok().body(
            String.format("failure_rate=%s, status_code=%s, delay_ms=%d, delay_rate=%s",
                failureRate.get(), statusCode.get(), delayMs.get(), delayRate.get()));
    }

    // DTOs
    public static class FailureConfig {
        private Double failure_rate;
        private Integer status_code;

        public Double getFailure_rate() { return failure_rate; }
        public void setFailure_rate(Double failure_rate) { this.failure_rate = failure_rate; }

        public Integer getStatus_code() { return status_code; }
        public void setStatus_code(Integer status_code) { this.status_code = status_code; }
    }

    public static class LatencyConfig {
        private Integer delay_ms;
        private Double delay_rate;

        public Integer getDelay_ms() { return delay_ms; }
        public void setDelay_ms(Integer delay_ms) { this.delay_ms = delay_ms; }

        public Double getDelay_rate() { return delay_rate; }
        public void setDelay_rate(Double delay_rate) { this.delay_rate = delay_rate; }
    }
}