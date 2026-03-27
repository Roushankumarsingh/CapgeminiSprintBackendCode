package com.wallet_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wallet_service.entity.EventRecord;
import java.util.*;

public interface EventRecordJpa extends JpaRepository<EventRecord, Long> {
	Optional<EventRecord> findByUserIdAndCampId(Long userId , Long id) ; // campaign id and the user id 
}
