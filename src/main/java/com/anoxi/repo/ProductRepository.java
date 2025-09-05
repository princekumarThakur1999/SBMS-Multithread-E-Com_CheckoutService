package com.anoxi.repo;

import com.anoxi.entities.Product;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    List<Product> findBySkuIn(Collection<String> skus);
}