package com.anoxi.service;

import com.anoxi.entities.Product;
import com.anoxi.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final ProductRepository products;

    @Transactional
    public Map<Product,Integer> reserve(Map<String,Integer> skuQty) {
        // Retry for optimistic locking collisions
        int attempts = 0;
        while (true) {
            try {
                List<Product> list = products.findBySkuIn(skuQty.keySet());
                if (list.size() != skuQty.size()) throw new IllegalArgumentException("Unknown SKU in request");
                // validate stock
                for (Product p : list) {
                    int need = skuQty.get(p.getSku());
                    if (p.getStock() < need) {
                        throw new IllegalStateException("Insufficient stock for " + p.getSku());
                    }
                }
                // reserve
                for (Product p : list) {
                    int need = skuQty.get(p.getSku());
                    p.setStock(p.getStock() - need);
                    products.save(p);
                }
                // return map Product->qty
                Map<Product,Integer> lines = new LinkedHashMap<>();
                list.forEach(p -> lines.put(p, skuQty.get(p.getSku())));
                return lines;

            } catch (ObjectOptimisticLockingFailureException ex) {
                if (++attempts >= 3) throw ex; // bubble up after a few tries
            }
        }
    }

    @Transactional
    public void release(Map<Product,Integer> lines) {
        for (var e : lines.entrySet()) {
            Product p = e.getKey();
            p.setStock(p.getStock() + e.getValue());
            products.save(p);
        }
    }
}
