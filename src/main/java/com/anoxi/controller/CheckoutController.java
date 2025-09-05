package com.anoxi.controller;

import com.anoxi.dto.CheckoutRequest;
import com.anoxi.dto.CheckoutResponse;
import com.anoxi.service.CheckoutOrchestrator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CheckoutController {
    private final CheckoutOrchestrator orchestrator;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@Valid @RequestBody CheckoutRequest req) {
        CheckoutResponse resp = orchestrator.checkout(req);
        return ResponseEntity.ok(resp);
    }
}