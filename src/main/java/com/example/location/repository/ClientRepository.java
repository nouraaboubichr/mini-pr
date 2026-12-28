package com.example.location.repository;
import com.example.location.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ClientRepository extends JpaRepository<Client,Long> {
 boolean existsByCinIgnoreCase(String cin);
}
