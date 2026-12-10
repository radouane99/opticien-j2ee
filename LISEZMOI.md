# LISEZMOI — Guide d'installation, Eclipse IDE, WildFly et tests

**Projet J2EE N°11 — Opticien : commandes de lunettes**

---

## 1. Prérequis

- **Java Development Kit (JDK) 17** (testé avec Eclipse Temurin `17.0.21`)
- **Apache Maven 3.9.x** (testé avec `3.9.16`)
- **WildFly 42.0.0.Final** (Jakarta EE 11 : Servlet 6.1, JSP 4.0, JSTL 3.0, JPA 3.2 / Hibernate 7.4, H2 2.4)
- **Eclipse IDE for Enterprise Java and Web Developers** (avec **m2e** et **JBoss Tools** pour piloter WildFly)
- **Git**

---

## 2. Configuration de Java 17 et Maven 3.9

Vérifier que `JAVA_HOME` pointe vers JDK 17 et que Maven 3.9 est accessible :

```powershell
# Exemple sous Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
java -version
mvn -v
```

Résultat attendu : `Apache Maven 3.9.x` et `Java version: 17.x`.

---

## 3. Importation et exécution dans Eclipse IDE

Le projet respecte la structure standard **Maven WAR** (aucune dépendance propriétaire à Eclipse : `.project`, `.classpath` et `.settings/` sont régénérés proprement par m2e).

1. Ouvrir **Eclipse IDE for Enterprise Java and Web Developers**.
2. Cliquer sur **File → Import…**.
3. Sélectionner **Maven → Existing Maven Projects** puis **Next**.
4. Dans **Root Directory**, sélectionner le dossier `opticien-j2ee`.
5. Vérifier que `pom.xml` est coché puis cliquer sur **Finish**.
6. Faire clic droit sur `opticien-j2ee` → **Maven → Update Project…** → **OK** et vérifier dans **Maven Dependencies** la présence de `jakarta.jakartaee-web-api-11.0.0.jar`.
7. Vérifier le JDK 17 dans **Properties → Java Build Path** et les facettes **Java 17** et **Dynamic Web Module 6.0** dans **Properties → Project Facets**.
8. Dans l'onglet **Servers**, ajouter un serveur **WildFly** pointant vers votre installation `wildfly-42.0.0.Final` (avec le runtime JDK 17).
9. Clic droit sur le serveur WildFly → **Add and Remove…** → ajouter `opticien-j2ee` → **Finish**.
10. Démarrer WildFly depuis l'onglet **Servers** (**Start**).
11. Vérifier dans la **Console** Eclipse les logs `[Opticien] Tables JPA vérifiées dans H2 : [CLIENT, COMMANDE, MONTURE]` et `[Opticien] Jeu de données initialisé : 5 clients, 11 montures, 5 commandes.`, puis ouvrir l'application dans le navigateur.

---

## 4. Configuration WildFly et Datasource H2 (`ExampleDS`)

Le fichier `src/main/resources/META-INF/persistence.xml` utilise la datasource officielle fournie par défaut dans `standalone.xml` :

- **Unité de persistance :** `opticienPU` (`transaction-type="RESOURCE_LOCAL"`)
- **Nom JNDI :** `java:jboss/datasources/ExampleDS`
- **URL JDBC H2 par défaut :** `jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`

Pour vérifier la datasource sur WildFly en cours d'exécution :
- Via la console d'administration `http://127.0.0.1:9990` → **Configuration → Subsystems → Datasources & Drivers → Datasources → ExampleDS → Test Connection**, ou
- Via `jboss-cli` :
  ```powershell
  jboss-cli.bat --connect --command="/subsystem=datasources/data-source=ExampleDS:test-connection-in-pool"
  ```
  Résultat attendu : `"outcome" => "success", "result" => [true]`.

---

## 5. Construction du WAR et tests Maven

```bash
# Exécuter uniquement les tests unitaires JUnit 5 (9 tests)
mvn test

# Nettoyer, compiler, tester et générer target/opticien-j2ee.war
mvn clean package
```

Le fichier généré est : `target/opticien-j2ee.war`.

---

## 6. Déploiement manuel sur WildFly (hors Eclipse)

```powershell
# Démarrer WildFly avec JDK 17
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
& "<WILDFLY_HOME>\bin\standalone.bat"

# Déployer le WAR
Copy-Item -Force target\opticien-j2ee.war "<WILDFLY_HOME>\standalone\deployments\"
```

Attendre la création du fichier marqueur `opticien-j2ee.war.deployed` dans `standalone\deployments\`.

---

## 7. URLs de l'application

- **Accueil :** `http://127.0.0.1:8080/opticien-j2ee/`
- **Catalogue (F1) :** `http://127.0.0.1:8080/opticien-j2ee/montures`
- **Filtre par prix (F2) :** `http://127.0.0.1:8080/opticien-j2ee/montures?max=1200`
- **Connexion (F5) :** `http://127.0.0.1:8080/opticien-j2ee/connexion`
- **Commande (F3, protégé par `AuthFilter`) :** `http://127.0.0.1:8080/opticien-j2ee/commande?montureId=1`
- **Suivi de fabrication (F4, protégé par `AuthFilter`) :** `http://127.0.0.1:8080/opticien-j2ee/suivi`
- **Déconnexion :** `http://127.0.0.1:8080/opticien-j2ee/deconnexion`

---

## 8. Comptes clients de démonstration

Au premier démarrage, `DataSeeder` insère 5 clients, 11 montures (10 disponibles + 1 en rupture) et 5 commandes réparties sur les 5 statuts de fabrication. **Tous les mots de passe sont stockés sous forme hachée PBKDF2-HMAC-SHA256 avec sel aléatoire** (`PasswordUtil`).

| Client | E-mail | Mot de passe | Commandes pré-remplies |
|---|---|---|---|
| **Salma Alaoui (compte démo principal)** | `client@opticien.ma` | `Opticien2026!` | `id=1` (`COMMANDE_PRETE`), `id=2` (`MONTAGE_EN_COURS`), `id=3` (`VERRES_EN_FABRICATION`) |
| Youssef Bennani | `youssef.bennani@opticien.ma` | `Opticien2026!` | `id=4` (`CONTROLE_QUALITE`) |
| Nadia Tazi | `nadia.tazi@opticien.ma` | `Opticien2026!` | `id=5` (`COMMANDE_ENREGISTREE`) |
| Karim Idrissi | `karim.idrissi@opticien.ma` | `Opticien2026!` | — |
| Amina Berrada | `amina.berrada@opticien.ma` | `Opticien2026!` | — |

### Note sur la règle de validité d'ordonnance
`OrdonnanceValidationService` applique un paramètre applicatif configurable (`DUREE_MAX_DEFAUT_MOIS = 12`, modifiable via le constructeur `new OrdonnanceValidationService(mois)`) en plus du contrôle des corrections OD/OG, de la cohérence cylindre/axe et de la date de fin de validité indiquée sur l'ordonnance. Cette durée par défaut est une règle de démonstration documentée et non une règle médicale réglementaire.

---

## 9. Scénarios de test de soutenance

1. **Catalogue (F1) :** ouvrir `/montures` → vérifier l'affichage des 10 montures disponibles numérotées `#1` à `#10` (`varStatus`).
2. **Filtre valide (F2) :** saisir `1200` → URL `/montures?max=1200`, 4 montures affichées, bandeau « Filtre actif ».
3. **Filtre invalide (F2) :** ouvrir `/montures?max=abc` ou `/montures?max=-50` → message d'erreur clair.
4. **Protection par `AuthFilter` (F6) :** sans être connecté, ouvrir `/commande?montureId=1` → redirection HTTP `302` vers `/connexion`.
5. **Connexion (F5) :** saisir `client@opticien.ma` / `Opticien2026!` → session créée, redirection vers la page demandée.
6. **Commande valide + PRG (F3) :** saisir `OD: -1.50 / -0.50 / 90`, `OG: -1.25 / -0.25 / 85`, dates valides → `INSERT INTO COMMANDE` + redirection `302` vers `/suivi?id=...&created=1`.
7. **Commande invalide refusée (F3) :** saisir un cylindre non nul sans axe ou une date de validité passée → refusée avec liste des erreurs, aucune ligne ajoutée en base.
8. **Suivi horodaté (F4) :** ouvrir `/suivi?id=2` (`MONTAGE_EN_COURS`) et `/suivi?id=1` (`COMMANDE_PRETE`) → vérifier la frise des 5 étapes, les horodatages et le message `c:choose`.
9. **Isolation inter-clients (F4) :** connecté en tant que Salma (`client@opticien.ma`), ouvrir `/suivi?id=4` (commande de Youssef) → HTTP `403` et message « Accès refusé ».
10. **Journalisation (F6) :** consulter la console WildFly → lignes `[JournalFiltre]` avec date, méthode, URI, code HTTP et durée en ms (sans mot de passe).
11. **Erreur 404 (F7) :** ouvrir `/opticien-j2ee/page-inexistante` → affichage propre de `erreur.jsp` sans stack trace.
12. **Déconnexion (F5) :** cliquer sur **Déconnexion** (`/deconnexion`) → session invalidée.

---

## 10. Dépannage

- **`http://localhost:8080/opticien-j2ee/` renvoie 404 sous Windows :** si Docker Desktop ou WSL est actif, `localhost` peut résoudre en IPv6 (`::1:8080`) intercepté par `wslrelay`, alors que WildFly écoute par défaut sur IPv4 (`127.0.0.1:8080`). Utiliser `http://127.0.0.1:8080/opticien-j2ee/` ou démarrer WildFly avec `-b 0.0.0.0`.
- **Mauvaise version de Java dans le terminal :** vérifier `java -version` et forcer `$env:JAVA_HOME` sur le dossier du JDK 17 avant de lancer `mvn` ou `standalone.bat`.
- **Conflit Eclipse JDT / `persistence.xml` lors d'un `mvn clean package` en ligne de commande :** déjà résolu dans `pom.xml` via `<webResources>` sur `maven-war-plugin`, qui copie toujours `src/main/resources` dans `WEB-INF/classes`.
- **Données remises à zéro après redémarrage de WildFly :** normal avec H2 en mémoire (`jdbc:h2:mem:test`) ; `DataSeeder` recrée automatiquement le jeu de données propre à chaque redémarrage.
