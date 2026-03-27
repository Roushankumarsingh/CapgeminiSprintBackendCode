package com.wallet_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wallet_service.entity.Wallet;
import java.util.*;

public interface WalletJpa extends JpaRepository<Wallet, Long> {
	Optional<Wallet> findByUserId(Long userId) ; 
}
