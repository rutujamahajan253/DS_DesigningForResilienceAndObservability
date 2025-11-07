package com.example.clientservice.controller;

import com.example.clientservice.service.BackendCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/*
// Part A version without resilience4j
@RestController
public class ClientController {

    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);
    private final BackendCallerService backendCallerService;

    public ClientController(BackendCallerService backendCallerService) {
        this.backendCallerService = backendCallerService;
    }

    @GetMapping("/invoke")
    public String invokeBackend() {
        logger.info("Calling backend service (Part A baseline)...");
        try {
            String result = backendCallerService.callBackend();
            logger.info("⬅Received response: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error reaching backend: {}", e.getMessage());
            return "Error: " + e.getMessage();
        }
    }
}
*/

// Part B version with resilience4j
@RestController
public class ClientController {
    private static final Logger log = LoggerFactory.getLogger(ClientController.class);
    private final BackendCallerService backend;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> task;

    public ClientController(BackendCallerService backend) {
        this.backend = backend;
    }

    @GetMapping("/start")
    public String startLoad() {
        if (task != null && !task.isCancelled()) {
            return "Load already running";
        }
        log.info("Starting load generator: calling backend every 1s");
        task = scheduler.scheduleAtFixedRate(() -> {
            String result = backend.callBackend();
            log.info("Load result: {}", result);
        }, 0, 1, TimeUnit.SECONDS);
        return "Load started";
    }

    @GetMapping("/stop")
    public String stopLoad() {
        if (task != null) {
            task.cancel(true);
            log.info("Stopped load generator");
            return "Load stopped";
        }
        return "No load running";
    }
}