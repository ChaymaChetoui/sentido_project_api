package com.gestion.sentidoh.repository;

import com.gestion.sentidoh.entities.TauxPositifsParMois;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TauxPositifsParMoisRepository extends JpaRepository<TauxPositifsParMois, Long> {
	List<TauxPositifsParMois> findByAnnee(int annee);

}
