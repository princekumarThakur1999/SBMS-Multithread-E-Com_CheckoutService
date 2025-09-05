package com.anoxi.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
public class FraudService {

    @Async("ioExecutor")
    public CompletableFuture<Boolean> checkAsync(String email, long amountCents) {
        return CompletableFuture.supplyAsync(() -> {
            try { TimeUnit.MILLISECONDS.sleep(300); } catch (InterruptedException ignored) {}
            // Simple rule: large order + throwaway domain = risky
            boolean suspiciousDomain = email.endsWith("@example.net");
            boolean highAmount = amountCents > 250_000; // > ₹2,500.00 if cents
            return !(suspiciousDomain && highAmount); // true = pass
        });
    }
}
