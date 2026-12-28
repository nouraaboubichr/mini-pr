package com.example.location.web;
import com.example.location.model.*;
import com.example.location.repository.*;
import com.example.location.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.Sort;

@Controller
public class LocationController {
 private final VoitureRepository voitures;private final ClientRepository clients;private final LocationRepository locations;private final LocationService service;
 private static final List<String> SEGMENTS=List.of("Citadine","Compacte","SUV","Berline","Utilitaire");
 public LocationController(VoitureRepository v,ClientRepository c,LocationRepository l,LocationService s){voitures=v;clients=c;locations=l;service=s;}
 @ModelAttribute("segments") public List<String> segments(){return SEGMENTS;}
 @ModelAttribute("statuts") public Statut[] statuts(){return Statut.values();}
 private List<Voiture> flotte(){return voitures.findAll(Sort.by("marque","modele"));}
 private List<Client> clientele(){return clients.findAll(Sort.by("nom"));}
 private List<Location> contrats(){return locations.findAll(Sort.by(Sort.Direction.DESC,"dateDebut","id"));}
 private String msg(Exception e){return e instanceof IllegalArgumentException?e.getMessage():"Opération impossible. Vérifiez les données et les contrats liés.";}
 private String texte(String s){if(s==null||s.isBlank())throw new IllegalArgumentException("Tous les champs sont obligatoires.");return s.trim();}
 @GetMapping("/")
 public String accueil(Model m){
  List<Voiture> vs=flotte();List<Location> ls=contrats();
  long actifs=ls.stream().filter(x->x.getStatut()==Statut.EN_COURS).count();
  long disponibles=vs.stream().filter(Voiture::isDisponible).count();
  long occupes=ls.stream().filter(x->x.getStatut()==Statut.EN_COURS).map(x->x.getVoiture().getId()).distinct().count();
  List<Location> terminees=ls.stream().filter(x->x.getStatut()==Statut.TERMINEE).toList();
  BigDecimal revenu=terminees.stream().map(Location::getMontantTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
  Map<String,BigDecimal> modeles=new TreeMap<>(),mois=new TreeMap<>();
  for(Location l:terminees){modeles.merge(l.getVoiture().getNomComplet(),l.getMontantTotal(),BigDecimal::add);mois.merge(YearMonth.from(l.getDateDebut()).toString(),l.getMontantTotal(),BigDecimal::add);}
  m.addAttribute("totalVoitures",vs.size());m.addAttribute("disponibles",disponibles);m.addAttribute("actifs",actifs);
  m.addAttribute("occupation",vs.isEmpty()?0:Math.round(100.0*occupes/vs.size()));m.addAttribute("revenu",revenu);
  m.addAttribute("modeles",modeles);m.addAttribute("mois",mois);m.addAttribute("recentes",ls.stream().limit(5).toList());
  return "dashboard";
 }
 @GetMapping("/voitures")
 public String voitures(@RequestParam(defaultValue="")String segment,@RequestParam(defaultValue="")String dispo,Model m){
  m.addAttribute("voitures",flotte().stream().filter(v->segment.isBlank()||v.getSegment().equals(segment)).filter(v->dispo.isBlank()||String.valueOf(v.isDisponible()).equals(dispo)).toList());
  m.addAttribute("segment",segment);m.addAttribute("dispo",dispo);return "voitures";
 }
 @GetMapping("/voitures/form")
 public String voitureForm(@RequestParam(required=false)Long id,Model m){m.addAttribute("voiture",id==null?new Voiture():voitures.findById(id).orElseThrow());return "voiture-form";}
 @PostMapping("/voitures/save")
 public String voitureSave(@RequestParam(required=false)Long id,@RequestParam String immatriculation,@RequestParam String marque,@RequestParam String modele,@RequestParam String segment,@RequestParam BigDecimal prixJour,@RequestParam(defaultValue="false")boolean disponible,RedirectAttributes r){
  try{
   if(prixJour.signum()<=0||!SEGMENTS.contains(segment))throw new IllegalArgumentException("Prix et segment invalides.");
   Voiture v=id==null?new Voiture():voitures.findById(id).orElseThrow();
   if(disponible&&id!=null&&locations.existsByVoitureIdAndStatut(id,Statut.EN_COURS))throw new IllegalArgumentException("Contrat en cours : voiture indisponible.");
   if((id==null||!v.getImmatriculation().equalsIgnoreCase(immatriculation.trim()))&&voitures.existsByImmatriculationIgnoreCase(immatriculation.trim()))throw new IllegalArgumentException("Immatriculation déjà enregistrée.");
   v.setImmatriculation(texte(immatriculation));v.setMarque(texte(marque));v.setModele(texte(modele));v.setSegment(segment);v.setPrixJour(prixJour);v.setDisponible(disponible);voitures.save(v);r.addFlashAttribute("success","Voiture enregistrée.");
  }catch(Exception e){r.addFlashAttribute("error",msg(e));return "redirect:/voitures/form"+(id==null?"":"?id="+id);}
  return "redirect:/voitures";
 }
 @PostMapping("/voitures/{id}/delete")
 public String voitureDelete(@PathVariable Long id,RedirectAttributes r){try{if(locations.existsByVoitureId(id))throw new IllegalArgumentException("Impossible de supprimer une voiture liée à un contrat.");voitures.deleteById(id);r.addFlashAttribute("success","Voiture supprimée.");}catch(Exception e){r.addFlashAttribute("error",msg(e));}return "redirect:/voitures";}
 @GetMapping("/clients")
 public String clients(Model m){m.addAttribute("clients",clientele());return "clients";}
 @GetMapping("/clients/form")
 public String clientForm(@RequestParam(required=false)Long id,Model m){m.addAttribute("client",id==null?new Client():clients.findById(id).orElseThrow());return "client-form";}
 @PostMapping("/clients/save")
 public String clientSave(@RequestParam(required=false)Long id,@RequestParam String nom,@RequestParam String cin,@RequestParam String telephone,RedirectAttributes r){
  try{Client c=id==null?new Client():clients.findById(id).orElseThrow();
   if((id==null||!c.getCin().equalsIgnoreCase(cin.trim()))&&clients.existsByCinIgnoreCase(cin.trim()))throw new IllegalArgumentException("CIN déjà enregistré.");
   c.setNom(texte(nom));c.setCin(texte(cin));c.setTelephone(texte(telephone));clients.save(c);r.addFlashAttribute("success","Client enregistré.");
  }catch(Exception e){r.addFlashAttribute("error",msg(e));return "redirect:/clients/form"+(id==null?"":"?id="+id);}return "redirect:/clients";
 }
 @PostMapping("/clients/{id}/delete")
 public String clientDelete(@PathVariable Long id,RedirectAttributes r){try{if(locations.existsByClientId(id))throw new IllegalArgumentException("Client lié à un contrat.");clients.deleteById(id);r.addFlashAttribute("success","Client supprimé.");}catch(Exception e){r.addFlashAttribute("error",msg(e));}return "redirect:/clients";}
 @GetMapping("/locations")
 public String locations(@RequestParam(defaultValue="")String statut,@RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate debut,@RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate fin,Model m){
  m.addAttribute("locations",contrats().stream().filter(x->statut.isBlank()||x.getStatut().name().equals(statut)).filter(x->debut==null||!x.getDateFin().isBefore(debut)).filter(x->fin==null||!x.getDateDebut().isAfter(fin)).toList());
  m.addAttribute("statut",statut);m.addAttribute("debut",debut);m.addAttribute("fin",fin);return "locations";
 }
 @GetMapping("/locations/form")
 public String locationForm(@RequestParam(required=false)Long id,Model m){
  Location l=id==null?new Location():locations.findById(id).orElseThrow();
  if(id==null){l.setDateDebut(LocalDate.now());l.setDateFin(LocalDate.now().plusDays(1));l.setStatut(Statut.EN_COURS);}
  m.addAttribute("location",l);m.addAttribute("voitures",flotte());m.addAttribute("clients",clientele());return "location-form";
 }
 @PostMapping("/locations/save")
 public String locationSave(@RequestParam(required=false)Long id,@RequestParam Long voitureId,@RequestParam Long clientId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate dateDebut,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate dateFin,@RequestParam Statut statut,RedirectAttributes r){
  try{service.save(id,voitureId,clientId,dateDebut,dateFin,statut);r.addFlashAttribute("success","Contrat enregistré.");}catch(Exception e){r.addFlashAttribute("error",msg(e));return "redirect:/locations/form"+(id==null?"":"?id="+id);}return "redirect:/locations";
 }
 @PostMapping("/locations/{id}/statut")
 public String statut(@PathVariable Long id,@RequestParam Statut statut,RedirectAttributes r){
  try{Location l=locations.findById(id).orElseThrow();service.save(id,l.getVoiture().getId(),l.getClient().getId(),l.getDateDebut(),l.getDateFin(),statut);r.addFlashAttribute("success","Statut mis à jour.");}catch(Exception e){r.addFlashAttribute("error",msg(e));}return "redirect:/locations";
 }
 @PostMapping("/locations/{id}/delete")
 public String locationDelete(@PathVariable Long id,RedirectAttributes r){try{service.delete(id);r.addFlashAttribute("success","Contrat supprimé.");}catch(Exception e){r.addFlashAttribute("error",msg(e));}return "redirect:/locations";}
}
