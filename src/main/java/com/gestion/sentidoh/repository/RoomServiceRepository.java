package com.gestion.sentidoh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gestion.sentidoh.entities.RoomService;
@Repository
public interface RoomServiceRepository extends JpaRepository<RoomService, Long>{
	List<RoomService> findBySpecialite(String specialite);
	List<RoomService> findByFirstNameContainingIgnoreCase(String firstName);
    List<RoomService> findByLastNameContainingIgnoreCase(String lastName);
    List<RoomService> findByEmail(String email);

}
