package com.example.clientservice.controller;

import com.example.clientservice.service.BackendCallerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
public class ClientController {
    private static final Logger logger = LoggerFactory.getLogger(ClientController.class);

    @Autowired
    private BackendCallerService caller;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final AtomicBoolean loadRunning = new AtomicBoolean(false);
    private ScheduledFuture<?> loadTask;

    // Single call: useful for manual testing
    @GetMapping("/call")
    public String callOnce() {
        return caller.callBackendOnce();
    }

    // Start continuous load calling backend every second
    @PostMapping("/start-load")
    public String startLoad() {
        if (loadRunning.compareAndSet(false, true)) {
            logger.info("Starting load generator: calling backend every 1s");
            loadTask = scheduler.scheduleAtFixedRate(() -> {
                String result = caller.callBackendOnce();
                logger.info("Load result: {}", result);
            }, 0, 1, TimeUnit.SECONDS);
            return "Load started";
        } else {
            return "Load already running";
        }
    }

    // Stop load generator
    @PostMapping("/stop-load")
    public String stopLoad() {
        if (loadRunning.compareAndSet(true, false)) {
            loadTask.cancel(true);
            logger.info("Load stopped");
            return "Load stopped";
        } else {
            return "Load not running";
        }
    }

    @PreDestroy
    public void cleanup() {
        scheduler.shutdownNow();
    }
}