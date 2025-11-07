package com.example.backendservice.model;

public record LatencyConfig(long delayMs, double delayRate) {
    public static LatencyConfig defaults() { return new LatencyConfig(0, 0.0); }
}