package com.anoxi.service;

import com.anoxi.entities.Payment;
import com.anoxi.repo.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository payments;

    public record PaymentResult(boolean ok, String reason) {}

    @Async("ioExecutor")
    public CompletableFuture<PaymentResult> chargeAsync(String orderNumber, long amountCents, String token) {
        return CompletableFuture.supplyAsync(() -> {
            // Simulate I/O: latency + deterministic rule
            try { TimeUnit.MILLISECONDS.sleep(500); } catch (InterruptedException ignored) {}
            boolean ok = !"fail".equalsIgnoreCase(token);
            String reason = ok ? null : "Card declined";
            return new PaymentResult(ok, reason);
        }).thenApply(res -> {
            // Persist payment record (blocking I/O is fine here; thread is from ioExecutor)
            Payment p = new Payment();
            p.setOrderNumber(orderNumber);
            p.setAmountCents(amountCents);
            p.setStatus(res.ok ? "SUCCESS" : "FAILED");
            p.setFailureReason(res.reason);
            payments.save(p);
            return res;
        });
    }
}
