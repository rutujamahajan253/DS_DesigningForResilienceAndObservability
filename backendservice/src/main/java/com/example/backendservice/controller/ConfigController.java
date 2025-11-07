package com.example.backendservice.controller;

import com.example.backendservice.model.FailureConfig;
import com.example.backendservice.model.LatencyConfig;
import com.example.backendservice.service.ConfigState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/config")
public class ConfigController {
    private static final Logger log = LoggerFactory.getLogger(ConfigController.class);
    private final ConfigState state;
    public ConfigController(ConfigState state) { this.state = state; }

    @PostMapping("/failure")
    public ResponseEntity<?> setFailure(@RequestBody FailureConfig cfg) {
        state.setFailure(cfg);
        log.warn("Updated failure config: rate={} status={}", cfg.failureRate(), cfg.statusCode());
        return ResponseEntity.ok(cfg);
    }

    @PostMapping("/latency")
    public ResponseEntity<?> setLatency(@RequestBody LatencyConfig cfg) {
        state.setLatency(cfg);
        log.warn("Updated latency config: delayMs={} rate={}", cfg.delayMs(), cfg.delayRate());
        return ResponseEntity.ok(cfg);
    }

    @GetMapping
    public ResponseEntity<?> getConfig() {
        return ResponseEntity.ok(
            java.util.Map.of("failure", state.getFailure(), "latency", state.getLatency())
        );
    }
}