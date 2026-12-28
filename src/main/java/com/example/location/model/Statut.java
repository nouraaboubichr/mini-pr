package com.example.location.model;
public enum Statut {
 EN_COURS("En cours"), TERMINEE("Terminée"), ANNULEE("Annulée");
 private final String libelle;
 Statut(String libelle){this.libelle=libelle;}
 public String getLibelle(){return libelle;}
}
