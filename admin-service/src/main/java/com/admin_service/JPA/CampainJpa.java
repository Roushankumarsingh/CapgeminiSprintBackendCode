package com.admin_service.JPA;

import org.springframework.data.jpa.repository.JpaRepository;

import com.admin_service.entity.Campaign;

public interface CampainJpa  extends JpaRepository<Campaign, Long>{

}
