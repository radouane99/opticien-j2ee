# Projet J2EE N°11 — Opticien : commandes de lunettes

Application web Jakarta EE (architecture MVC) permettant à un opticien de présenter son catalogue de montures, de valider les ordonnances ophtalmologiques de ses clients avant toute commande et d'offrir un suivi horodaté de chaque étape de fabrication des verres.

---

## Objectif

- Consulter le catalogue des montures disponibles et filtrer par prix maximum.
- Authentifier les clients en toute sécurité (mots de passe hachés PBKDF2-HMAC-SHA256, `HttpSession`).
- Contrôler strictement la validité d'une ordonnance (corrections OD/OG, cohérence cylindre/axe, dates de prescription et de validité) avant d'enregistrer toute commande.
- Persister les commandes dans une transaction JPA explicite (`persist`, `commit`, `rollback`) et appliquer le modèle **PRG** (*Post/Redirect/Get*).
- Permettre à chaque client de suivre l'avancement horodaté de ses propres commandes uniquement.
- Protéger les accès côté serveur par filtre (`AuthFilter`), journaliser les requêtes (`JournalFiltre`) et gérer proprement les erreurs HTTP (`404` et `java.lang.Exception`).

---

## Fonctionnalités implémentées (F1 à F7)

| Code | Fonctionnalité | URL | Composants | Notions clés |
|---|---|---|---|---|
| **F1** | Catalogue des montures | `GET /montures` | `MontureServlet`, `MontureDAO`, `montures.jsp` | JPQL, `c:forEach`, `varStatus`, `forward()` |
| **F2** | Filtre par prix maximum | `GET /montures?max=` | `MontureServlet`, `MontureService`, `MontureDAO` | `param.max`, `setParameter()`, EL |
| **F3** | Commander une monture | `POST /commande` | `CommandeServlet`, `CommandeService`, `OrdonnanceValidationService` | `doPost()`, transaction, `persist()`, `rollback()`, `sendRedirect()` (PRG) |
| **F4** | Suivi de fabrication | `GET /suivi?id=` | `CommandeServlet`, `CommandeDAO`, `suivi.jsp` | `find()`, `c:choose`, 5 étapes horodatées, contrôle propriétaire (HTTP 403) |
| **F5** | Connexion / Déconnexion | `POST /connexion`, `GET /deconnexion` | `AuthServlet`, `ClientDAO`, `connexion.jsp` | `getSingleResult()`, `NoResultException`, `HttpSession`, `sendRedirect()` |
| **F6** | Garde et journalisation | `/commande`, `/suivi` et `/*` | `AuthFilter`, `JournalFiltre` | `chain.doFilter()`, `sendRedirect()`, journalisation console sans données sensibles |
| **F7** | Gestion des erreurs | `web.xml` | `erreur.jsp` | `<error-page>` `404` et `java.lang.Exception`, aucune stack trace exposée |

---

## Technologies utilisées

- **Langage & Build :** Java 17 (Temurin), Apache Maven 3.9, packaging `WAR`
- **Jakarta EE 11 (WildFly 42.0.0.Final) :** Jakarta Servlet 6.1, JSP 4.0, JSTL 3.0 (`jakarta.tags.*`), EL 6.0
- **Persistance :** Jakarta Persistence (JPA 3.2), Hibernate ORM 7.4, JPQL paramétrée
- **Base de données :** H2 Database via la datasource officielle WildFly `java:jboss/datasources/ExampleDS`
- **Interface :** HTML5, CSS3 responsive, JavaScript léger (aucun scriptlet Java dans les JSP)
- **Qualité & Gestion de versions :** JUnit 5 (9 tests unitaires), Git

---

## Architecture MVC

```text
opticien-j2ee/
├── pom.xml
├── README.md
├── LISEZMOI.md
├── docs/
│   ├── rapport/
│   │   ├── rapport-projet.md
│   │   └── rapport-projet.pdf
│   └── screenshots/
│       ├── CP1-maven/
│       ├── CP2-entities/
│       ├── CP3-dao-jpql/
│       ├── CP4-catalogue/
│       ├── CP5-commandes/
│       └── CP6-suivi-filtres/
└── src/
    ├── main/
    │   ├── java/ma/opticien/
    │   │   ├── model/      # Monture, Client, Commande, @Embeddable Ordonnance, StatutFabrication
    │   │   ├── dao/        # MontureDAO, ClientDAO, CommandeDAO (EntityManager + JPQL)
    │   │   ├── service/    # MontureService, OrdonnanceValidationService, CommandeService
    │   │   ├── servlet/    # MontureServlet, CommandeServlet, AuthServlet
    │   │   ├── filter/     # AuthFilter, JournalFiltre
    │   │   ├── listener/   # AppInitListener (init JPA + vérification tables + DataSeeder)
    │   │   └── util/       # JPAUtil, PasswordUtil (PBKDF2), DataSeeder
    │   ├── resources/META-INF/persistence.xml
    │   └── webapp/
    │       ├── index.jsp
    │       ├── assets/{css/style.css, js/app.js, images/}
    │       └── WEB-INF/{web.xml, views/{montures,connexion,commande,suivi,erreur}.jsp}
    └── test/java/ma/opticien/
```

---

## Installation rapide

> Pour le guide détaillé (Eclipse IDE, WildFly, `ExampleDS`, dépannage et scénarios de test), consulter [LISEZMOI.md](LISEZMOI.md).

```bash
# 1. Compiler, lancer les tests unitaires et générer target/opticien-j2ee.war
mvn clean package

# 2. Copier target/opticien-j2ee.war dans <WILDFLY_HOME>/standalone/deployments/
#    puis démarrer WildFly 42 (JDK 17)
```

- **URL de l'application :** `http://127.0.0.1:8080/opticien-j2ee/` (ou `http://localhost:8080/opticien-j2ee/`)
- **Compte client de démonstration :** `client@opticien.ma` / `Opticien2026!`

---

## Aperçu des captures d'écran authentiques

| Catalogue filtré (`GET /montures?max=1200`) | Suivi de fabrication horodaté (`GET /suivi?id=2`) |
|---|---|
| ![Filtre prix](docs/screenshots/CP4-catalogue/02-filtre-prix-max-1200.png) | ![Suivi fabrication](docs/screenshots/CP6-suivi-filtres/01-suivi-fabrication-horodate.png) |

| Ordonnance invalide refusée (`POST /commande`) | Journal des accès (`JournalFiltre`) |
|---|---|
| ![Ordonnance invalide](docs/screenshots/CP5-commandes/04-ordonnance-invalide-refusee.png) | ![JournalFiltre](docs/screenshots/CP6-suivi-filtres/05-journal-acces-console.png) |

L'ensemble des 30 captures d'écran classées par point de contrôle se trouve dans `docs/screenshots/CP1-maven` à `CP6-suivi-filtres`.

---

## Historique Git par point de contrôle

- **CP1** — `chore: initialize Maven WAR project and WildFly deployment`
- **CP2** — `feat: implement Monture Client Commande JPA entities`
- **CP3** — `feat: implement DAO and JPQL queries`
- **CP4** — `feat: implement monture catalog and price filtering`
- **CP5** — `feat: implement validated eyeglasses orders and PRG`
- **CP6** — `feat: implement fabrication tracking authentication and filters`
- **Docs** — `docs: add screenshots report and Eclipse setup guide`
