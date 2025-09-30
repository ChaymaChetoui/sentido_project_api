package com.gestion.sentidoh.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reviewTitle;   
    @Column(length = 2000)// titre
    private String originalSentence;
    @Column(length = 2000)
    private String translatedSentence;
    private String language;
    private Double reviewRating;       // note
    private String source;
    private LocalDateTime reviewDate;  // date de l'avis

    @OneToMany(mappedBy = "avis", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<AspectSentiment> aspects;

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReviewTitle() { return reviewTitle; }
    public void setReviewTitle(String reviewTitle) { this.reviewTitle = reviewTitle; }

    public String getOriginalSentence() { return originalSentence; }
    public void setOriginalSentence(String originalSentence) { this.originalSentence = originalSentence; }

    public String getTranslatedSentence() { return translatedSentence; }
    public void setTranslatedSentence(String translatedSentence) { this.translatedSentence = translatedSentence; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }



    public Double getReviewRating() {
		return reviewRating;
	}
	public void setReviewRating(Double reviewRating) {
		this.reviewRating = reviewRating;
	}
	public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public LocalDateTime getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDateTime reviewDate) { this.reviewDate = reviewDate; }

    public List<AspectSentiment> getAspects() { return aspects; }
    public void setAspects(List<AspectSentiment> aspects) {
        this.aspects = aspects;
        if(aspects != null) {
            aspects.forEach(a -> a.setAvis(this));
        }
    }
}
