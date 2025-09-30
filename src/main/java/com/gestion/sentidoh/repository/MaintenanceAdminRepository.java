package com.gestion.sentidoh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gestion.sentidoh.entities.MaintenanceAdmin;

@Repository
public interface MaintenanceAdminRepository extends JpaRepository<MaintenanceAdmin, Long>{
	}
