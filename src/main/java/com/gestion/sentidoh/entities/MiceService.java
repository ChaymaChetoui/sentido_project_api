package com.gestion.sentidoh.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class MiceService extends Service{
	
	 private String miceName;
	
	 private String superficie;
	 @Lob
	 @Column(columnDefinition = "TEXT")
	 private String description;
	 private String imageUrl;
	public String getMiceName() {
		return miceName;
	}
	public void setMiceName(String miceName) {
		this.miceName = miceName;
	}
	public String getSuperficie() {
		return superficie;
	}
	public void setSuperficie(String superficie) {
		this.superficie = superficie;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getImageUrl() {
		return imageUrl;
	}
	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}
	 

}
