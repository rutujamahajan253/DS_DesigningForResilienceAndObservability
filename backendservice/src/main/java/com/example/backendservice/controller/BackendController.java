package com.example.backendservice.controller;

import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class BackendController {

    private static final Logger logger = LoggerFactory.getLogger(BackendController.class);
    private final Random rng = new Random();

    @GetMapping("/process")
    public ResponseEntity<String> process() throws InterruptedException {
        double failureRate = ConfigController.failureRate.get();
        int statusCode = ConfigController.statusCode.get();
        int delayMs = ConfigController.delayMs.get();
        double delayRate = ConfigController.delayRate.get();

        // Maybe delay
        if (delayMs > 0 && rng.nextDouble() < delayRate) {
            logger.info("Introducing delay of {}ms", delayMs);
            Thread.sleep(delayMs);
        }

        // Maybe fail
        if (failureRate > 0 && rng.nextDouble() < failureRate) {
            logger.warn("Simulated failure (status {})", statusCode);
            // Return configured error code
            return ResponseEntity.status(statusCode).body("Simulated failure");
        }

        // Normal success
        logger.info("Process OK");
        return ResponseEntity.ok("Processed OK");
    }
}