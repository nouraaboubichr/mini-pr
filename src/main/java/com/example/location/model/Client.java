package com.example.location.model;
import jakarta.persistence.*;
@Entity
public class Client {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String nom;
 @Column(nullable=false,unique=true) private String cin;
 @Column(nullable=false) private String telephone;
 public Client(){}
 public Client(String nom,String cin,String telephone){this.nom=nom;this.cin=cin;this.telephone=telephone;}
 public Long getId(){return id;}
 public String getNom(){return nom;} public void setNom(String v){nom=v;}
 public String getCin(){return cin;} public void setCin(String v){cin=v;}
 public String getTelephone(){return telephone;} public void setTelephone(String v){telephone=v;}
}
