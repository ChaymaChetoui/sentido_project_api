package com.gestion.sentidoh.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.gestion.sentidoh.entities.Reservation;

import java.util.Optional;
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByLoginToken(String token);
}
