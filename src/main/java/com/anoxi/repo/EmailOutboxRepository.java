package com.anoxi.repo;

import com.anoxi.entities.EmailOutbox;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmailOutboxRepository extends JpaRepository<EmailOutbox, Long> {

    @Query("""
     select e from EmailOutbox e
     where e.status = 'NEW'
     order by e.id
  """)
    List<EmailOutbox> takeBatch(Pageable pageable);

    @Modifying
    @Query("update EmailOutbox e set e.status = :status where e.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}