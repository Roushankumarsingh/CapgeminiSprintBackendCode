package com.wallet_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.wallet_service.entity.LedgerEntry;
import com.wallet_service.enums.LedgerType;

import java.time.LocalDateTime;
import java.util.*;

public interface LedgerJpa extends JpaRepository<LedgerEntry, Long> {
	
	
	@Query("select count(l) from LedgerEntry l where l.walletId = :walletId and l.createdAt between :start and :end  and l.type = :type ")
	long countTodayTotalTransaction(@Param("walletId")Long walletId , @Param("start")  LocalDateTime start , @Param("end") LocalDateTime end , @Param("type")  LedgerType type )  ;
	
	@Query("select COALESCE(sum(l.amount),0)  from LedgerEntry l where l.walletId = :walletId and l.createdAt between :start and :end and l.type = :type ")
	double sumTodayTotalAmount(@Param("walletId") Long walletId  , @Param("start") LocalDateTime start , @Param("end") LocalDateTime end ,@Param("type") LedgerType type  ) ; 
	
	
	
	
}
