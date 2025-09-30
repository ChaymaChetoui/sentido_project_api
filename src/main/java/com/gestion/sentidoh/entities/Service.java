package com.gestion.sentidoh.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import models.ServiceType;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType name;
    
    @PrePersist
    @PreUpdate
    public void determineServiceType() {
        if (this.name == null) {
            if (this instanceof Room) {
                this.name = ServiceType.CHAMBRE;
            } else if (this instanceof MiceService) {
                this.name = ServiceType.MICE;
            }
            // Ajoutez d'autres conditions pour vos autres services
        }
    }


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public ServiceType getName() {
		return name;
	}

	public void setName(ServiceType name) {
		this.name = name;
	}

	
    

}