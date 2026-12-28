package com.example.location.repository;
import com.example.location.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LocationRepository extends JpaRepository<Location,Long> {
 boolean existsByVoitureIdAndStatut(Long id, Statut statut);
 boolean existsByVoitureId(Long id);
 boolean existsByClientId(Long id);
 java.util.List<Location> findByVoitureIdAndStatut(Long id,Statut statut);
}
