# Mini-projet Thymeleaf — Location de voitures

Application MVC Spring Boot 3.2.1, Thymeleaf, Spring Data JPA et Hibernate. Java 17 minimum.

## Exécution du projet
Décompresser le ZIP dans un dossier (les fichiers du projet sont directement à la racine).
Avec Maven installé :
```sh
mvn spring-boot:run
```
Puis ouvrir http://localhost:8080/
La base H2 est persistée localement dans data/locationdb. Six véhicules, quatre clients et cinq contrats fictifs sont insérés au premier démarrage pour faciliter la démonstration.
Pour ne pas insérer de données de démonstration : `--app.demo-data=false`.

Une version précompilée est fournie dans dist/ : garder dist/lib/ à côté du JAR.
```sh
java -jar dist/location-voitures.jar
```

## Fonctionnalités
- Véhicules : création, modification, suppression si aucun contrat lié, tarifs, segment et disponibilité.
- Clients : création, modification et suppression si aucun contrat lié.
- Locations : création, modification, suppression, retour (terminée) et annulation via le formulaire.
- Montant = nombre de jours × tarif journalier (la date de fin est exclusive pour le calcul).
- Un seul contrat actif par véhicule ; la création le rend indisponible et le retour / l'annulation le rend disponible.
- Filtres véhicules par segment et disponibilité, contrats par statut et chevauchement de période.
- Tableau de bord : véhicules disponibles, taux d'occupation (véhicules avec contrat actif / parc), revenus réalisés des contrats terminés par modèle et par mois de début.
- Gestion de données fictives, sans authentification. Application de démonstration locale.

## Base MySQL (option)
Créer la base avec database.sql, démarrer MySQL, renseigner DB_URL / DB_USER / DB_PASSWORD puis lancer :
```sh
java -jar dist/location-voitures.jar --spring.profiles.active=mysql
```
Hibernate crée les tables. La variante MySQL est fournie mais n'a pas été testée sur serveur MySQL ici.

## Architecture
- model : Voiture, Client, Location, Statut.
- repository : interfaces JpaRepository.
- service : règles métier et transactions.
- web : contrôleur MVC.
- resources/templates : vues Thymeleaf.
- resources/static/css : styles.

Les tests fonctionnels ont été effectués sur l'application Spring Boot avec H2 en mémoire. La compilation locale a utilisé ECJ (Java 17).

## Vérification fonctionnelle reproductible (option)
Démarrer une base de test isolée :
```sh
java -jar dist/location-voitures.jar --server.port=8096 --spring.datasource.url=jdbc:h2:mem:locationtest --spring.jpa.hibernate.ddl-auto=create-drop
```
Dans un autre terminal, installer Playwright puis exécuter le scénario :
```sh
pip install playwright
playwright install chromium
python tests/smoke.py
```
Le scénario vérifie les pages, filtres, créations, modifications, montant automatique, refus de double location, retour et suppressions. Il doit être exécuté sur une base de démonstration neuve.
<img width="715" height="460" alt="image" src="https://github.com/user-attachments/assets/d456a037-2780-4b34-bd73-fa38a1d8bea2" />
<img width="717" height="453" alt="image" src="https://github.com/user-attachments/assets/79bfd3c2-dbe2-4686-b3f2-a287a76c63cb" />
<img width="713" height="458" alt="image" src="https://github.com/user-attachments/assets/656c3aab-2cae-477c-a817-55a43755a93e" />



