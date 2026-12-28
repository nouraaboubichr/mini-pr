package com.example.location.service;
import com.example.location.model.*;
import com.example.location.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DemoData implements CommandLineRunner {
 private final VoitureRepository v;private final ClientRepository c;private final LocationService s;
 @Value("${app.demo-data:true}") private boolean demo;
 public DemoData(VoitureRepository v,ClientRepository c,LocationService s){this.v=v;this.c=c;this.s=s;}
 private Voiture voiture(String plaque,String marque,String modele,String segment,String tarif){return v.save(new Voiture(plaque,marque,modele,segment,new BigDecimal(tarif)));}
 public void run(String...args){
  if(!demo||v.count()>0||c.count()>0)return;
  Voiture a=voiture("12345-A-6","Dacia","Logan","Berline","250");
  Voiture b=voiture("67890-B-6","Renault","Clio","Citadine","280");
  Voiture d=voiture("34567-C-6","Hyundai","Tucson","SUV","550");
  Voiture e=voiture("89213-D-6","Peugeot","208","Citadine","300");
  Voiture f=voiture("54321-E-6","Volkswagen","Golf","Compacte","350");
  Voiture g=voiture("76453-F-6","Fiat","Doblo","Utilitaire","400");
  Client x=c.save(new Client("Sara Amrani","DE10001","0612345678"));
  Client y=c.save(new Client("Youssef Bennani","DE10002","0623456789"));
  Client z=c.save(new Client("Imane Alaoui","DE10003","0634567890"));
  Client k=c.save(new Client("Omar El Idrissi","DE10004","0645678901"));
  LocalDate t=LocalDate.now();
  s.save(null,a.getId(),x.getId(),t.minusMonths(1).minusDays(3),t.minusMonths(1),Statut.TERMINEE);
  s.save(null,b.getId(),y.getId(),t.minusDays(10),t.minusDays(5),Statut.TERMINEE);
  s.save(null,d.getId(),z.getId(),t.minusDays(1),t.plusDays(3),Statut.EN_COURS);
  s.save(null,f.getId(),k.getId(),t,t.plusDays(5),Statut.EN_COURS);
  s.save(null,e.getId(),x.getId(),t.minusDays(15),t.minusDays(12),Statut.ANNULEE);
 }
}
