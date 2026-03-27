package com.wallet_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wallet_service.entity.Idempotency;
import java.util.*;


public interface IdempotencyJpa  extends JpaRepository<Idempotency, Long> {
	Optional<Idempotency> findByKey(String key) ; 
}
