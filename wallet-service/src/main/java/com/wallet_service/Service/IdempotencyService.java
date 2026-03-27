package com.wallet_service.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.wallet_service.JPA.IdempotencyJpa;
import com.wallet_service.entity.Idempotency;


@Service
public class IdempotencyService {
	private final IdempotencyJpa ijpa ; 
	public IdempotencyService(IdempotencyJpa ijpa) {
		this.ijpa = ijpa ; 
	}
	
	@Transactional(propagation =  Propagation.REQUIRES_NEW)
	public void save(Idempotency idm) {
		ijpa.save(idm) ; 
	}
	public Optional<Idempotency> find(String key){
		return ijpa.findByKey(key) ;
	}
}
