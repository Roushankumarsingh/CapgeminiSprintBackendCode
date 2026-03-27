package com.user_service.UserRepo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.user_service.entity.OtpTable;
import java.util.*;

public interface OtpRepo extends JpaRepository<OtpTable, Long> {
	Optional<OtpTable>   findByEmail(String email) ; 
}
