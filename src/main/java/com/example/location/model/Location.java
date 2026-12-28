package com.example.location.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Entity
public class Location {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private LocalDate dateDebut;
 @Column(nullable=false) private LocalDate dateFin;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal montantTotal;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Statut statut;
 @ManyToOne(optional=false) @JoinColumn(name="voiture_id",nullable=false) private Voiture voiture;
 @ManyToOne(optional=false) @JoinColumn(name="client_id",nullable=false) private Client client;
 public Long getId(){return id;}
 public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate v){dateDebut=v;}
 public LocalDate getDateFin(){return dateFin;} public void setDateFin(LocalDate v){dateFin=v;}
 public BigDecimal getMontantTotal(){return montantTotal;} public void setMontantTotal(BigDecimal v){montantTotal=v;}
 public Statut getStatut(){return statut;} public void setStatut(Statut v){statut=v;}
 public Voiture getVoiture(){return voiture;} public void setVoiture(Voiture v){voiture=v;}
 public Client getClient(){return client;} public void setClient(Client v){client=v;}
}
