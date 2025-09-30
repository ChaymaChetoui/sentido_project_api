package com.gestion.sentidoh.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.gestion.sentidoh.entities.AspectSentiment;

public interface AspectSentimentRepository extends JpaRepository<AspectSentiment, Long> {
	  @Query("SELECT a.aspect AS aspect, a.sentiment AS sentiment, COUNT(a) AS count " +
	           "FROM AspectSentiment a " +
	           "GROUP BY a.aspect, a.sentiment")
	    List<Map<String, Object>> countSentimentsByAspect();
}
