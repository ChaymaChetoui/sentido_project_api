package com.gestion.sentidoh.entities;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;

@Entity
public class RoomService extends User {
	 private String specialite;
	 @OneToMany
	 (mappedBy = "assignedRoomService")
	 //(mappedBy = "assignedRoomService", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	 @JsonIgnore
	  //  @JsonIgnoreProperties({"assignedRoomService", "hibernateLazyInitializer", "handler"})
	 private Set<Reclamation> assignedReclamations = new HashSet<>();

	public String getSpecialite() {
		return specialite;
	}

	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}

	public Set<Reclamation> getAssignedReclamations() {
		return assignedReclamations;
	}

	public void setAssignedReclamations(Set<Reclamation> assignedReclamations) {
		this.assignedReclamations = assignedReclamations;
	}
	 public void addReclamation(Reclamation reclamation) {
	        this.assignedReclamations.add(reclamation);
	        reclamation.setAssignedRoomService(this);
	    }
	    
	    // Méthode utilitaire pour retirer une réclamation
	    public void removeReclamation(Reclamation reclamation) {
	        this.assignedReclamations.remove(reclamation);
	        reclamation.setAssignedRoomService(null);
	    }
}
 