package com.gestion.sentidoh.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gestion.sentidoh.entities.Avis;

public interface AvisRepository extends JpaRepository<Avis, Long> {
	 boolean existsByOriginalSentence(String originalSentence);
	 @Query("SELECT a FROM Avis a JOIN a.aspects asp WHERE asp.aspect = :aspect AND asp.sentiment = 'negative'")
	 List<Avis> findByAspectNegatif(@Param("aspect") String aspect);
	 List<Avis> findByReviewDateBetween(LocalDateTime startDate, LocalDateTime endDate);
	    
	 @Query("SELECT COUNT(a) FROM Avis a WHERE a.aspects IS NOT EMPTY AND " +
	           "EXISTS (SELECT asp FROM a.aspects asp WHERE asp.sentiment = 'positive')")
	    long countByPositiveSentiment();
	    }