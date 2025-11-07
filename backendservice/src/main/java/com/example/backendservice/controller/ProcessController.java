package com.example.backendservice.controller;

import com.example.backendservice.service.ConfigState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProcessController {
    private static final Logger log = LoggerFactory.getLogger(ProcessController.class);
    private final ConfigState state;

    public ProcessController(ConfigState state) { this.state = state; }

    @GetMapping("/process")
    public ResponseEntity<String> process() throws InterruptedException {
        long delay = state.maybeDelay();
        if (delay > 0) {
            log.info("Applying artificial latency: {} ms", delay);
            Thread.sleep(delay);
        }
        if (state.shouldFail()) {
            int status = state.getFailure().statusCode();
            log.warn("Simulating failure with status {}", status);
            return ResponseEntity.status(status).body("Simulated failure");
        }
        return ResponseEntity.ok("Processed OK");
    }
}