package com.example.location.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
public class Voiture {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String immatriculation;
 @Column(nullable=false) private String marque;
 @Column(nullable=false) private String modele;
 @Column(nullable=false) private String segment;
 @Column(nullable=false) private boolean disponible=true;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal prixJour;
 public Voiture(){}
 public Voiture(String immatriculation,String marque,String modele,String segment,BigDecimal prixJour){
  this.immatriculation=immatriculation;this.marque=marque;this.modele=modele;this.segment=segment;this.prixJour=prixJour;
 }
 public Long getId(){return id;}
 public String getImmatriculation(){return immatriculation;} public void setImmatriculation(String v){immatriculation=v;}
 public String getMarque(){return marque;} public void setMarque(String v){marque=v;}
 public String getModele(){return modele;} public void setModele(String v){modele=v;}
 public String getSegment(){return segment;} public void setSegment(String v){segment=v;}
 public boolean isDisponible(){return disponible;} public void setDisponible(boolean v){disponible=v;}
 public BigDecimal getPrixJour(){return prixJour;} public void setPrixJour(BigDecimal v){prixJour=v;}
 public String getNomComplet(){return marque+" "+modele;}
}
