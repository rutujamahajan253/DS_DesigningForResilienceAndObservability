package com.example.backendservice.service;

import com.example.backendservice.model.FailureConfig;
import com.example.backendservice.model.LatencyConfig;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ConfigState {
    private final AtomicReference<FailureConfig> failure = new AtomicReference<>(FailureConfig.defaults());
    private final AtomicReference<LatencyConfig> latency = new AtomicReference<>(LatencyConfig.defaults());

    public FailureConfig getFailure() { return failure.get(); }
    public LatencyConfig getLatency() { return latency.get(); }

    public void setFailure(FailureConfig cfg) { failure.set(cfg); }
    public void setLatency(LatencyConfig cfg) { latency.set(cfg); }

    public boolean shouldFail() {
        return ThreadLocalRandom.current().nextDouble() < getFailure().failureRate();
    }

    public long maybeDelay() {
        if (ThreadLocalRandom.current().nextDouble() < getLatency().delayRate()) {
            return getLatency().delayMs();
        }
        return 0;
    }
}