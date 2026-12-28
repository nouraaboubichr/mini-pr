package com.example.location.repository;
import com.example.location.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface VoitureRepository extends JpaRepository<Voiture,Long> {
 boolean existsByImmatriculationIgnoreCase(String immatriculation);
}
