package com.anoxi.service;

import com.anoxi.dto.CheckoutRequest;
import com.anoxi.dto.CheckoutResponse;
import com.anoxi.entities.Order;
import com.anoxi.entities.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
public class CheckoutOrchestrator {

    private final InventoryService inventory;
    private final OrderService orders;
    private final PaymentService payment;
    private final FraudService fraud;

    public CheckoutResponse checkout(CheckoutRequest req) {
        // 1) Validate + reserve inventory (T1)
        Map<String,Integer> skuQty = new LinkedHashMap<>();
        req.items().forEach(i -> skuQty.put(i.sku(), i.qty()));
        Map<Product,Integer> lines = inventory.reserve(skuQty);
        Order order = orders.createPending(req.email(), lines);

        try {
            long total = order.getTotalCents();

            // 2) Run payment + fraud in parallel (CompletableFuture)
            CompletableFuture<PaymentService.PaymentResult> fPay =
                    payment.chargeAsync(order.getOrderNumber(), total, req.paymentToken());
            CompletableFuture<Boolean> fFraud = fraud.checkAsync(req.email(), total);

            CompletableFuture.allOf(fPay, fFraud).get(3, TimeUnit.SECONDS); // timeout guard

            boolean payOk = fPay.join().ok();
            boolean fraudOk = fFraud.join();

            if (payOk && fraudOk) {
            // 3) Confirm order + write outbox (T2)
                orders.confirm(order);
                return new CheckoutResponse(order.getOrderNumber(), "CONFIRMED", total);
            } else {
                String reason = !payOk ? "PAYMENT_FAILED" : "FRAUD_BLOCKED";
                orders.cancel(order, reason);
                inventory.release(lines);
                return new CheckoutResponse(order.getOrderNumber(), "CANCELED", total);
            }

        } catch (TimeoutException te) {
            orders.cancel(order, "TIMEOUT");
            inventory.release(lines);
            return new CheckoutResponse(order.getOrderNumber(), "CANCELED", order.getTotalCents());
        } catch (Exception ex) {
            orders.cancel(order, "INTERNAL_ERROR");
            inventory.release(lines);
            throw new RuntimeException("Checkout failed: " + ex.getMessage(), ex);
        }
    }
}