package com.gestion.sentidoh.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
public class RapportMensuel {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(columnDefinition = "LONGTEXT")
    private String moisActuel;

    @Column(columnDefinition = "LONGTEXT")
    private String moisPrecedent;


    @Column(length = 10000)
    private String analyseIA;

    private LocalDateTime dateCreation;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getMoisActuel() {
		return moisActuel;
	}

	public void setMoisActuel(String moisActuel) {
		this.moisActuel = moisActuel;
	}

	public String getMoisPrecedent() {
		return moisPrecedent;
	}

	public void setMoisPrecedent(String moisPrecedent) {
		this.moisPrecedent = moisPrecedent;
	}

	public String getAnalyseIA() {
		return analyseIA;
	}

	public void setAnalyseIA(String analyseIA) {
		this.analyseIA = analyseIA;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}

	public void setDateCreation(LocalDateTime dateCreation) {
		this.dateCreation = dateCreation;
	}

	public RapportMensuel(String moisActuel, String moisPrecedent, String analyseIA) {
        this.moisActuel = moisActuel;
        this.moisPrecedent = moisPrecedent;
        this.analyseIA = analyseIA;
        this.dateCreation = LocalDateTime.now();
    }

    
}
