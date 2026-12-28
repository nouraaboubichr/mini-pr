package com.example.location.service;
import com.example.location.model.*;
import com.example.location.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.util.Objects;
@Service
public class LocationService {
 private final VoitureRepository voitures;
 private final ClientRepository clients;
 private final LocationRepository locations;
 public LocationService(VoitureRepository voitures,ClientRepository clients,LocationRepository locations){
  this.voitures=voitures;this.clients=clients;this.locations=locations;
 }
 @Transactional
 public synchronized Location save(Long id,Long voitureId,Long clientId,LocalDate debut,LocalDate fin,Statut statut){
  if(debut==null||fin==null||!fin.isAfter(debut)) throw new IllegalArgumentException("La date de fin doit être après la date de début.");
  if(statut==null)throw new IllegalArgumentException("Statut obligatoire.");
  Voiture v=voitures.findById(voitureId).orElseThrow(()->new IllegalArgumentException("Voiture introuvable."));
  Client c=clients.findById(clientId).orElseThrow(()->new IllegalArgumentException("Client introuvable."));
  Location l=id==null?new Location():locations.findById(id).orElseThrow(()->new IllegalArgumentException("Location introuvable."));
  Voiture ancienne=l.getVoiture();
  boolean etaitActive=l.getStatut()==Statut.EN_COURS;
  boolean memeVoiture=ancienne!=null&&Objects.equals(ancienne.getId(),v.getId());
  if(statut==Statut.EN_COURS){
   boolean autreActive=locations.findByVoitureIdAndStatut(v.getId(),Statut.EN_COURS).stream().anyMatch(x->!Objects.equals(x.getId(),id));
   if(autreActive||(!v.isDisponible()&&!(memeVoiture&&etaitActive))) throw new IllegalArgumentException("Cette voiture est déjà indisponible.");
  }
  boolean recalc=l.getId()==null||!memeVoiture||!Objects.equals(l.getDateDebut(),debut)||!Objects.equals(l.getDateFin(),fin);
  l.setVoiture(v);l.setClient(c);l.setDateDebut(debut);l.setDateFin(fin);l.setStatut(statut);
  if(recalc)l.setMontantTotal(v.getPrixJour().multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(debut,fin))));
  l=locations.saveAndFlush(l);
  if(etaitActive&&ancienne!=null&&(!memeVoiture||statut!=Statut.EN_COURS)){
   if(!locations.existsByVoitureIdAndStatut(ancienne.getId(),Statut.EN_COURS)){ancienne.setDisponible(true);voitures.save(ancienne);}
  }
  if(statut==Statut.EN_COURS){v.setDisponible(false);voitures.save(v);}
  return l;
 }
 @Transactional
 public synchronized void delete(Long id){
  Location l=locations.findById(id).orElseThrow(()->new IllegalArgumentException("Location introuvable."));
  Voiture v=l.getVoiture();boolean active=l.getStatut()==Statut.EN_COURS;
  locations.delete(l);locations.flush();
  if(active&&!locations.existsByVoitureIdAndStatut(v.getId(),Statut.EN_COURS)){v.setDisponible(true);voitures.save(v);}
 }
}
