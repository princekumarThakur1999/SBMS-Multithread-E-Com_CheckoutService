package com.anoxi.service;

import com.anoxi.entities.EmailOutbox;
import com.anoxi.repo.EmailOutboxRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {
    private final EmailOutboxRepository outbox;
    private final EmailService email;

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void drain() {
        List<EmailOutbox> batch = outbox.takeBatch(PageRequest.of(0, 50));
        for (EmailOutbox e : batch) {
            try {
                JsonNode json = e.getPayload();
                email.sendOrderConfirmed(json.get("email").asText(), json.get("orderNumber").asText());
                e.setStatus("SENT");
                e.setSentAt(Instant.now());
                e.setLastError(null);
            } catch (Exception ex) {
                e.setStatus("FAILED");
                e.setLastError(ex.getMessage());
            }
        }
    }
}
