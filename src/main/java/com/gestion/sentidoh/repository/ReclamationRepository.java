package com.gestion.sentidoh.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gestion.sentidoh.entities.Reclamation;

import models.ReclamationStatus;
@Repository
public interface ReclamationRepository extends JpaRepository<Reclamation, Long>{
	List<Reclamation> findByRoomNumber(Integer roomNumber);
    List<Reclamation> findByStatus(ReclamationStatus status);
    List<Reclamation> findByAssignedRoomServiceId(Long roomServiceId);
    List<Reclamation> findByDateAfter(LocalDateTime date);

    @Query("SELECT r FROM Reclamation r LEFT JOIN FETCH r.assignedRoomService WHERE r.roomNumber = :roomNumber")
    List<Reclamation> findByRoomNumberWithRoomService(@Param("roomNumber") Integer roomNumber);
    
    @Query("SELECT r FROM Reclamation r LEFT JOIN FETCH r.assignedRoomService WHERE r.status = :status")
    List<Reclamation> findByStatusWithRoomService(@Param("status") ReclamationStatus status);
    
    @Query("SELECT r FROM Reclamation r LEFT JOIN FETCH r.assignedRoomService WHERE r.assignedRoomService.id = :roomServiceId")
    List<Reclamation> findByAssignedRoomServiceIdWithRoomService(@Param("roomServiceId") Long roomServiceId);
    
    @Query("SELECT r FROM Reclamation r LEFT JOIN FETCH r.assignedRoomService")
    List<Reclamation> findAllWithRoomService();
    
    @Query("SELECT r FROM Reclamation r LEFT JOIN FETCH r.assignedRoomService WHERE r.id = :id")
    Reclamation findByIdWithRoomService(@Param("id") Long id);
}
