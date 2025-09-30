package com.gestion.sentidoh.repository;

import com.gestion.sentidoh.entities.RapportMensuel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RapportRepository extends JpaRepository<RapportMensuel, Long> {

    @Query("SELECT r FROM RapportMensuel r WHERE r.moisActuel LIKE %:mois% OR r.moisPrecedent LIKE %:mois%")
    List<RapportMensuel> findByMois(@Param("mois") String mois);

    // Si vous voulez une recherche par mois et année
    @Query(value = "SELECT * FROM rapport_mensuel WHERE " +
           "(mois_actuel LIKE %:mois% OR mois_precedent LIKE %:mois%) AND " +
           "(EXTRACT(MONTH FROM date_creation) = :moisNum AND EXTRACT(YEAR FROM date_creation) = :annee)",
           nativeQuery = true)
    List<RapportMensuel> findByMoisAndAnnee(@Param("mois") String mois, 
                                           @Param("moisNum") int moisNum, 
                                           @Param("annee") int annee);
}