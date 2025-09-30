package com.gestion.sentidoh.entities;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import models.ReclamationStatus;

@Entity
public class Reclamation {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String text;
    
    @Enumerated(EnumType.STRING)
    private ReclamationStatus status;
    
    private Integer roomNumber;
    private LocalDateTime date;
   // @ManyToOne(fetch = FetchType.LAZY)
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "room_service_id", nullable = true)
    //@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "assignedReclamations"})    
    @JsonIgnore
   // @JsonBackReference
    private RoomService assignedRoomService;

    
    @Column(columnDefinition = "TEXT", nullable = true)
    private String signature;


	public String getSignature() {
		return signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public ReclamationStatus getStatus() {
		return status;
	}

	public void setStatus(ReclamationStatus status) {
		this.status = status;
	}

	public Integer getRoomNumber() {
		return roomNumber;
	}

	public void setRoomNumber(Integer roomNumber) {
		this.roomNumber = roomNumber;
	}

	public LocalDateTime getDate() {
		return date;
	}

	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	public RoomService getAssignedRoomService() {
		return assignedRoomService;
	}

	public void setAssignedRoomService(RoomService assignedRoomService) {
		this.assignedRoomService = assignedRoomService;
	}
    
}
