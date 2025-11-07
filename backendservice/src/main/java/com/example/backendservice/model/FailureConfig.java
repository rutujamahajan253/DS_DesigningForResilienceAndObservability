package com.example.backendservice.model;

public record FailureConfig(double failureRate, int statusCode) {
    public static FailureConfig defaults() { return new FailureConfig(0.0, 500); }
}