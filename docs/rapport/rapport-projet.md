![Université Privée de Fès (UPF)](logo-upf.jpg)

# Rapport de Projet J2EE — Projet N°11

## Opticien : commandes de lunettes

**Établissement :** Université Privée de Fès (UPF)  
**Filière :** Génie Informatique 4 (GI4)  
**Module :** Programmation distribuée J2EE / Jakarta EE  
**Sujet officiel :** Projet 11 — Opticien : commandes de lunettes  
**Réalisé par :** Radouane El Asri  
**Encadré par :** Pr. Tarik Hajji  
**Environnement cible :** Java 17 · Maven 3.9 · Jakarta EE 11 · WildFly 42.0.0.Final · Hibernate 7.4 · H2 Database · Eclipse IDE  
**Dépôt Git :** `https://github.com/radouane99/opticien-j2ee.git`  
**Date :** 10 décembre 2026

---

## 1. Page de garde

- **Intitulé :** Projet 11 — Opticien : commandes de lunettes
- **Type d'application :** Application web distribuée Jakarta EE empaquetée en archive `WAR`
- **Serveur d'applications :** WildFly 42.0.0.Final (Servlet 6.1, JSP 4.0, JSTL 3.0, JPA 3.2)
- **Base de données :** H2 Database via le datasource `java:jboss/datasources/ExampleDS`

---

## 2. Introduction

La gestion d'un magasin d'optique impose des contraintes métier fortes : chaque paire de lunettes est fabriquée sur mesure à partir d'une monture choisie dans le catalogue et d'une ordonnance ophtalmologique valide, puis suit un cycle d'atelier précis dont le client souhaite consulter l'avancement en toute confidentialité.

Ce rapport présente la conception, l'implémentation et la validation du **Projet 11 — Opticien : commandes de lunettes**, développé pas à pas selon les 6 points de contrôle (CP1 à CP6) en utilisant exclusivement les standards Jakarta EE (Servlets, JSP, JSTL, EL, Filtres, Listeners, JPA/Hibernate, JPQL) sans framework externe de substitution.

---

## 3. Contexte et objectif

L'application répond aux besoins suivants :

1. Consulter le catalogue des montures disponibles (`GET /montures`).
2. Filtrer les montures par prix maximum (`GET /montures?max=`).
3. Authentifier un client avec vérification d'un mot de passe haché (`POST /connexion`) et gérer la déconnexion (`/deconnexion`).
4. Protéger côté serveur la création des commandes et l'accès au suivi grâce à un filtre (`AuthFilter`).
5. Contrôler systématiquement la disponibilité de la monture et la validité de l'ordonnance (corrections œil droit / œil gauche, cohérence cylindre/axe, dates de prescription et de validité) avant toute persistance transactionnelle (`POST /commande`, modèle PRG).
6. Suivre les 5 étapes horodatées de fabrication d'une commande (`GET /suivi?id=`) en garantissant qu'un client ne puisse jamais consulter la commande d'un autre client.
7. Journaliser chaque requête HTTP (`JournalFiltre`) et gérer proprement les erreurs HTTP (`404` et `java.lang.Exception`) sans divulguer d'informations techniques sensibles.

---

## 4. Technologies utilisées

| Couche | Technologie | Rôle |
|---|---|---|
| Langage & Build | Java 17 (Temurin), Maven 3.9.16 (`war`) | Compilation, tests unitaires, empaquetage `opticien-j2ee.war` |
| API Jakarta EE | `jakarta.jakartaee-web-api:11.0.0` (`provided`) | Servlets 6.1, JSP 4.0, JSTL 3.0, EL 6.0, JPA 3.2 |
| Serveur | WildFly 42.0.0.Final | Conteneur web Undertow, JPA/Hibernate 7.4, pool JDBC |
| Base de données | H2 2.4.240 (`java:jboss/datasources/ExampleDS`) | Persistance relationnelle |
| Interface | HTML5, CSS3, JSTL (`jakarta.tags.*`), EL, JS léger | Vues JSP sans scriptlets Java, échappement XSS (`<c:out>`) |
| Sécurité | PBKDF2-HMAC-SHA256 (`PasswordUtil`), `HttpSession` | Hachage salé des mots de passe, sessions `HttpOnly` |
| Tests & Versioning | JUnit 5 (`5.11.4`), Git | Validation unitaire (9 tests) et historique par CP |

Aucune dépendance `javax.*` n'est mélangée avec `jakarta.*`.

---

## 5. Architecture MVC

L'application suit une architecture **Modèle-Vue-Contrôleur (MVC)** en couches clairement séparées :

- **Modèle (`ma.opticien.model`) :** `Monture`, `Client`, `Commande`, `@Embeddable Ordonnance`, `StatutFabrication`.
- **Accès aux données (`ma.opticien.dao`) :** `MontureDAO`, `ClientDAO`, `CommandeDAO` utilisant `JPAUtil` (`EntityManager`) et des requêtes JPQL paramétrées.
- **Services métier (`ma.opticien.service`) :** `MontureService`, `OrdonnanceValidationService`, `CommandeService`, `CommandeValidationException`.
- **Contrôleurs (`ma.opticien.servlet`) :** `MontureServlet`, `CommandeServlet`, `AuthServlet` (stateless, aucune variable d'instance d'état utilisateur).
- **Filtres & Listener (`ma.opticien.filter`, `ma.opticien.listener`) :** `AuthFilter`, `JournalFiltre`, `AppInitListener`.
- **Vues (`WEB-INF/views/`) :** `montures.jsp`, `connexion.jsp`, `commande.jsp`, `suivi.jsp`, `erreur.jsp` (accessibles uniquement par `forward()` depuis les Servlets), plus les fragments `header.jspf` et `footer.jspf`.

---

## 6. Modèle de données et diagramme de classes

Conformément au périmètre officiel du CP2, le schéma comporte exactement **3 entités persistantes** (`MONTURE`, `CLIENT`, `COMMANDE`). Les données d'ordonnance sont modélisées via un objet valeur `@Embeddable` (`Ordonnance`) embarqué dans `Commande` avec `@Embedded`.

```mermaid
classDiagram
    class Client {
        +Long id
        +String nom
        +String prenom
        +String email [UNIQUE]
        +String motDePasse [PBKDF2]
        +String telephone
        +String adresse
    }
    class Monture {
        +Long id
        +String reference [UNIQUE]
        +String marque
        +String modele
        +String description
        +String couleur
        +BigDecimal prix [> 0]
        +String image
        +boolean disponible
    }
    class Commande {
        +Long id
        +String reference [UNIQUE]
        +LocalDateTime dateCommande
        +StatutFabrication statut
        +Ordonnance ordonnance [Embedded]
        +LocalDateTime dateEnregistrement
        +LocalDateTime dateVerresEnFabrication
        +LocalDateTime dateMontageEnCours
        +LocalDateTime dateControleQualite
        +LocalDateTime dateCommandePrete
        +avancerEtape(statut, horodatage)
    }
    class Ordonnance {
        <<Embeddable>>
        +BigDecimal sphereOd
        +BigDecimal cylindreOd
        +Integer axeOd
        +BigDecimal sphereOg
        +BigDecimal cylindreOg
        +Integer axeOg
        +LocalDate datePrescription
        +LocalDate dateValidite
        +String prescripteur
    }
    class StatutFabrication {
        <<enumeration>>
        COMMANDE_ENREGISTREE
        VERRES_EN_FABRICATION
        MONTAGE_EN_COURS
        CONTROLE_QUALITE
        COMMANDE_PRETE
    }

    Client "1" --> "0..*" Commande : passe
    Monture "1" --> "0..*" Commande : concerne
    Commande *-- "1" Ordonnance : @Embedded
    Commande --> "1" StatutFabrication : statut
```

---

## 7. Configuration JPA

Fichier `src/main/resources/META-INF/persistence.xml` :

- Unité de persistance : `opticienPU` en `transaction-type="RESOURCE_LOCAL"`.
- Source de données : `<non-jta-data-source>java:jboss/datasources/ExampleDS</non-jta-data-source>`.
- Propriétés Hibernate : `hibernate.hbm2ddl.auto=update`, `hibernate.show_sql=true`, `hibernate.format_sql=true`.
- `JPAUtil` maintient une unique instance d'`EntityManagerFactory` (initialisée au démarrage par `AppInitListener` et fermée à l'arrêt). Chaque DAO/service ouvre un `EntityManager` dédié et le ferme systématiquement dans un bloc `finally`.

---

## 8. DAO et requêtes JPQL

Toutes les requêtes JPQL utilisent des paramètres nommés (`setParameter`) afin de prévenir toute injection JPQL :

- **`MontureDAO.findDisponibles()` :**
  `SELECT m FROM Monture m WHERE m.disponible = true ORDER BY m.prix ASC, m.marque ASC`
- **`MontureDAO.findByPrixMax(BigDecimal max)` :**
  `SELECT m FROM Monture m WHERE m.disponible = true AND m.prix <= :max ORDER BY m.prix ASC, m.marque ASC`
- **`ClientDAO.findByEmail(String email)` :**
  `SELECT c FROM Client c WHERE LOWER(c.email) = LOWER(:email)` exécutée via `getSingleResult()` avec capture de `NoResultException`.
- **`CommandeDAO.findById(Long id)` :** `em.find(Commande.class, id)`.
- **`CommandeDAO.findByClientId(Long clientId)` :**
  `SELECT c FROM Commande c WHERE c.client.id = :clientId ORDER BY c.dateCommande DESC`.

Chaque écriture (`save`, `update`, `CommandeService.creerCommande`) ouvre une transaction explicite (`begin()` → `persist()`/`merge()` → `commit()`) avec `rollback()` garanti si `tx.isActive()` dans le bloc `catch`.

---

## 9. Présentation des fonctionnalités F1 à F7

- **F1 — Catalogue (`GET /montures`) :** `MontureServlet` récupère les 10 montures disponibles en JPQL, transmet la liste par `forward()` à `montures.jsp`, qui les affiche en cartes numérotées (`#1`..`#10`) via `c:forEach` et `varStatus`.
- **F2 — Filtre par prix (`GET /montures?max=`) :** `MontureService.validerPrixMax()` valide que la valeur est numérique et strictement positive, appelle `MontureDAO.findByPrixMax(:max)` et affiche le bandeau « Filtre actif » avec `${param.max}`.
- **F3 — Commande validée (`POST /commande`) :** identifie le client exclusivement depuis `sessionScope.clientId`, vérifie la disponibilité de la monture et la validité de l'ordonnance via `OrdonnanceValidationService` (sphère `[-20 ; +20]`, cylindre `[-10 ; +10]`, axe `[0 ; 180]` obligatoire si cylindre ≠ 0, dates cohérentes et non expirées, ancienneté configurable de 12 mois par défaut pour la démonstration), persiste en transaction et applique le modèle **PRG** (`sendRedirect("/suivi?id=" + id + "&created=1")`).
- **F4 — Suivi de fabrication (`GET /suivi?id=`) :** charge la commande avec `find()`, vérifie qu'elle appartient au client connecté (`HTTP 403` sinon), affiche la frise des 5 étapes horodatées (`dd/MM/yyyy à HH:mm`), les détails monture/ordonnance et un message adapté par `c:choose`.
- **F5 — Connexion / Déconnexion (`POST /connexion`, `/deconnexion`) :** recherche par e-mail (`getSingleResult()` + `NoResultException`), vérifie le hash PBKDF2-HMAC-SHA256, renouvelle la session (`HttpSession`) et redirige.
- **F6 — Garde et journal (`AuthFilter`, `JournalFiltre`) :** `AuthFilter` bloque l'accès non authentifié à `/commande` et `/suivi` (`HTTP 302` → `/connexion`) ; `JournalFiltre` (`/*`) trace date/heure, méthode HTTP, URI, code retour et durée (ms) sans jamais enregistrer de mot de passe.
- **F7 — Gestion des erreurs (`web.xml`, `erreur.jsp`) :** capture HTTP `404` et `java.lang.Exception` pour afficher une page claire sans stack trace ni chemin serveur.

---

## 10. Points de contrôle CP1 à CP6

| CP | Contenu réalisé | Vérification |
|---|---|---|
| **CP1** | Squelette Maven WAR, Java 17, `web.xml`, `index.jsp`, déploiement WildFly 42, test `ExampleDS` | `mvn clean package`, `opticien-j2ee.war.deployed`, `HTTP 200` |
| **CP2** | Entités `Monture`, `Client`, `Commande`, `@Embeddable Ordonnance`, `StatutFabrication`, `persistence.xml`, `JPAUtil`, `AppInitListener` | 3 tests JUnit + tables `[CLIENT, COMMANDE, MONTURE]` vérifiées dans H2 |
| **CP3** | `MontureDAO`, `ClientDAO`, `CommandeDAO`, `PasswordUtil` (PBKDF2), `DataSeeder` (5 clients, 11 montures, 5 commandes) | 4 tests JUnit + requêtes JPQL et SQL Hibernate vérifiées sur H2 |
| **CP4** | `MontureService`, `MontureServlet`, `montures.jsp` (`c:forEach`, `varStatus`, `param.max`), fragments et accueil | 6 tests JUnit + `/montures` (10), `/montures?max=1200` (4), `/montures?max=abc` (erreur) |
| **CP5** | `OrdonnanceValidationService`, `CommandeService`, `CommandeServlet`, `AuthServlet`, `commande.jsp`, `connexion.jsp`, `suivi.jsp` | 9 tests JUnit + commande valide (PRG `/suivi?id=6`) + ordonnance invalide refusée |
| **CP6** | `AuthFilter`, `JournalFiltre`, `erreur.jsp`, `web.xml` (`404`/`Exception`), frise 5 étapes horodatées, `app.js` | Redirection `302`, accès `403` autre client, logs `[JournalFiltre]`, page `404` propre |

---

## 11. Captures d'écran authentiques

### CP1 — Squelette Maven WAR et déploiement WildFly dans Eclipse IDE
![Structure Eclipse](../screenshots/CP1-maven/01-structure-projet.png)
![Build Maven Eclipse](../screenshots/CP1-maven/03-build-maven-success.png)
![Déploiement WildFly Eclipse](../screenshots/CP1-maven/04-deploiement-wildfly.png)
![Application déployée](../screenshots/CP1-maven/05-application-deployee-navigateur.png)

### CP2 — Entités JPA et persistence.xml dans Eclipse IDE
![Entité Monture](../screenshots/CP2-entities/01-entite-monture.png)
![Entité Commande](../screenshots/CP2-entities/03-entite-commande.png)
![Ordonnance embarquée](../screenshots/CP2-entities/04-embeddable-ordonnance.png)
![persistence.xml](../screenshots/CP2-entities/05-persistence-xml.png)

### CP3 — DAO et requêtes JPQL paramétrées dans Eclipse IDE
![MontureDAO](../screenshots/CP3-dao-jpql/01-monture-dao-jpql.png)
![ClientDAO](../screenshots/CP3-dao-jpql/02-client-dao-jpql.png)
![CommandeDAO](../screenshots/CP3-dao-jpql/03-commande-dao-transactions.png)
![SQL Hibernate JPQL](../screenshots/CP3-dao-jpql/04-sql-genere-hibernate-jpql.png)

### CP4 — Catalogue des montures et filtrage par prix
![Catalogue](../screenshots/CP4-catalogue/01-catalogue-montures.png)
![Filtre max=1200](../screenshots/CP4-catalogue/02-filtre-prix-max-1200.png)
![Filtre invalide](../screenshots/CP4-catalogue/03-filtre-prix-invalide.png)
![SQL Filtre prix Hibernate](../screenshots/CP2-entities/06-tables-h2-hibernate-ddl.png)

### CP5 — Commande validée, modèle PRG et refus d'ordonnance invalide
![Connexion client](../screenshots/CP5-commandes/01-connexion-client.png)
![Formulaire commande](../screenshots/CP5-commandes/02-formulaire-commande-ordonnance-valide.png)
![Redirection PRG suivi](../screenshots/CP5-commandes/03-commande-enregistree-redirection-suivi.png)
![Ordonnance invalide](../screenshots/CP5-commandes/04-ordonnance-invalide-refusee.png)

### CP6 — Suivi horodaté, garde `AuthFilter`, isolation client, `JournalFiltre` et erreur 404
![Suivi horodaté](../screenshots/CP6-suivi-filtres/01-suivi-fabrication-horodate.png)
![Redirection non connecté](../screenshots/CP6-suivi-filtres/02-acces-non-connecte-redirige.png)
![Commande autre client refusée](../screenshots/CP6-suivi-filtres/04-commande-autre-client-refusee.png)
![JournalFiltre](../screenshots/CP6-suivi-filtres/05-journal-acces-console.png)
![Erreur 404](../screenshots/CP6-suivi-filtres/06-erreur-404.png)

---

## 12. Tests fonctionnels et unitaires

| N° | Scénario testé | Statut | Preuve |
|---|---|---|---|
| 1 | Affichage du catalogue (`/montures`) | ✅ Validé | 10 montures disponibles affichées (`CP4/01`) |
| 2 | Filtrage par prix maximum (`/montures?max=1200`) | ✅ Validé | 4 montures + SQL `prix<=?` (`CP4/02`, `CP4/04`) |
| 3 | Filtre avec valeur invalide (`/montures?max=abc`) | ✅ Validé | Message d'erreur clair (`CP4/03`) |
| 4 | Connexion client (`client@opticien.ma`) | ✅ Validé | Session créée + vérification PBKDF2 (`CP5/01`) |
| 5 | Déconnexion (`/deconnexion`) | ✅ Validé | Session invalidée + `HTTP 302` → `/montures` (`CP6/05`) |
| 6 | Accès à `/commande` sans session (`AuthFilter`) | ✅ Validé | `HTTP 302` → `/connexion` (`CP6/02`) |
| 7 | Création commande avec ordonnance valide | ✅ Validé | `INSERT INTO COMMANDE` + statut `COMMANDE_ENREGISTREE` (`CP5/03`, `CP5/05`) |
| 8 | Refus commande avec ordonnance invalide/expirée | ✅ Validé | Liste détaillée des erreurs, 0 insertion (`CP5/04`) |
| 9 | Persistance et rollback transactionnel | ✅ Validé | `tx.begin/persist/commit` + `tx.rollback()` en erreur (`CommandeService`, `CommandeDAO`) |
| 10 | Redirection PRG après `POST /commande` | ✅ Validé | `HTTP 302` → `/suivi?id=6&created=1` (`CP5/03`) |
| 11 | Consultation du suivi et horodatage | ✅ Validé | Frise 5 étapes + dates conservées (`CP6/01`, `CP6/03`) |
| 12 | Protection des commandes d'un autre client | ✅ Validé | `HTTP 403` sur `/suivi?id=4` (`CP6/04`) |
| 13 | Journalisation des accès (`JournalFiltre`) | ✅ Validé | Lignes horodatées `200`/`302`/`403`/`404` + durée (`CP6/05`) |
| 14 | Page d'erreur HTTP 404 (`erreur.jsp`) | ✅ Validé | Rendu propre sans stack trace (`CP6/06`) |
| 15 | Tests unitaires JUnit 5 (`mvn test`) | ✅ Validé | 9/9 tests passés (modèle, prix, ordonnance, PBKDF2) |
| 16 | Construction WAR (`mvn clean package`) | ✅ Validé | `target/opticien-j2ee.war` généré avec `persistence.xml` |
| 17 | Déploiement WildFly 42 + datasource `ExampleDS` | ✅ Validé | `opticien-j2ee.war.deployed` + `test-connection-in-pool = true` |
| 18 | Importation et exécution dans Eclipse IDE (m2e / WTP / WildFly) | ✅ Validé | 0 erreur, 9/9 tests `BUILD SUCCESS`, `WildFly 27+ [Started, Synchronized]` (`CP1/01`, `CP1/03`, `CP1/04`, `CP6/05`) |

---

## 13. Historique Git

```text
235ba23 | 2026-12-10 | chore: initialize Maven WAR project and WildFly deployment
d13c45d | 2026-12-10 | feat: implement Monture Client Commande JPA entities
0b4a7b3 | 2026-12-10 | feat: implement DAO and JPQL queries
2801813 | 2026-12-10 | feat: add DataSeeder utility to initialize demo data idempotently
379991e | 2026-12-10 | feat: implement monture catalog and price filtering
6bd4e9d | 2026-12-10 | feat: implement validated eyeglasses orders and PRG
835d4b8 | 2026-12-10 | feat: implement fabrication tracking authentication and filters
```

---

## 14. Conclusion

Le Projet 11 (*Opticien : commandes de lunettes*) met en œuvre l'ensemble des piliers de Jakarta EE dans une application web complète, propre et défendable en soutenance : architecture MVC découplée, entités JPA avec objet embarqué `@Embeddable`, DAO transactionnels avec JPQL paramétrée, vues JSTL/EL sans scriptlets, validation métier stricte des ordonnances, modèle PRG, filtres de sécurité et de journalisation, gestion centralisée des erreurs et déploiement réel validé sur WildFly 42 avec H2 (`ExampleDS`).
