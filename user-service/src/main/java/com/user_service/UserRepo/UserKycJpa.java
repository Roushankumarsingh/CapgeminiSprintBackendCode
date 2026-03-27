package com.user_service.UserRepo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.user_service.entity.UserKyc;
import com.user_service.enums.kycStatus;

import java.util.*;

public interface UserKycJpa extends JpaRepository<UserKyc, Long>  {
	Optional<UserKyc> findByUserId(Long id) ;
	
	@Query("select k from UserKyc k where k.status = :status ")
	List<UserKyc> findAllPendingKyc(@Param("status")kycStatus status) ; 
}
