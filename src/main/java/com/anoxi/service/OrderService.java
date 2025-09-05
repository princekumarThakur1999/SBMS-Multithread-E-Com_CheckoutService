package com.anoxi.service;

import com.anoxi.entities.EmailOutbox;
import com.anoxi.entities.Order;
import com.anoxi.entities.OrderItem;
import com.anoxi.entities.Product;
import com.anoxi.repo.EmailOutboxRepository;
import com.anoxi.repo.OrderItemRepository;
import com.anoxi.repo.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final EmailOutboxRepository outbox;
    private final ObjectMapper mapper;

    @Transactional
    public Order createPending(String email, Map<Product,Integer> lines) {
        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID());
        order.setEmail(email);
        order.setStatus("PENDING");

        long total = 0;
        for (var e : lines.entrySet()) {
            Product p = e.getKey(); int qty = e.getValue();
            OrderItem it = new OrderItem();
            it.setOrder(order);
            it.setProduct(p);
            it.setQty(qty);
            it.setPriceCents(p.getPriceCents());
            order.getItems().add(it);
            total += (long) qty * p.getPriceCents();
        }
        order.setTotalCents(total);
        return orders.save(order);
    }

    @Transactional
    public void cancel(Order order, String reason) {
        order.setStatus("CANCELED");
        orders.save(order);
    }

    @Transactional
    public void confirm(Order order) {
        order.setStatus("CONFIRMED");
        orders.save(order);

        // Outbox event
        ObjectNode payload = mapper.createObjectNode()
                .put("email", order.getEmail())
                .put("orderNumber", order.getOrderNumber())
                .put("totalCents", order.getTotalCents());

        EmailOutbox e = new EmailOutbox();
        e.setEventType("ORDER_CONFIRMED");
        e.setPayload(payload);
        e.setStatus("NEW");
        outbox.save(e);
    }
}
