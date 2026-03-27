package com.wallet_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.*;
import com.wallet_service.entity.Transactions;
import com.wallet_service.enums.TransactionType;

public interface TransactionJpa extends JpaRepository<Transactions, Long> {
	
	@Query("select count(t) from Transactions t where t.fromUserId = :fromUser and t.type = :type  " ) 
	// if any of the top up is done then it will not get the 100 points
	long countTotalTopUpFromAccount(@Param("fromUser")Long fromUser ,@Param("type") TransactionType type) ; 
	
	
	@Query("select  COALESCE(sum(t.amount),0) from Transactions t where t.fromUserId = :fromUser and t.createdAt between :start and :end and t.type = :type ")
	double totalTopUpAmount(@Param("fromUser")Long fromUser ,@Param("start") LocalDateTime start ,@Param("end") LocalDateTime end , @Param("type") TransactionType type) ; 
	
}
