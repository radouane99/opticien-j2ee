package ma.opticien.util;

import ma.opticien.dao.ClientDAO;
import ma.opticien.dao.CommandeDAO;
import ma.opticien.dao.MontureDAO;
import ma.opticien.model.Client;
import ma.opticien.model.Commande;
import ma.opticien.model.Monture;
import ma.opticien.model.Ordonnance;
import ma.opticien.model.StatutFabrication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Initialise les données de démonstration de manière idempotente
 * (exécuté uniquement si les tables sont encore vides).
 * <p>
 * Tous les mots de passe sont hachés via {@link PasswordUtil#hash(String)} :
 * aucun mot de passe en clair n'est persisté en base.
 * </p>
 */
public final class DataSeeder {

        private static final Logger LOGGER = Logger.getLogger(DataSeeder.class.getName());

        private DataSeeder() {
        }

        public static void seedIfEmpty() {
                MontureDAO montureDAO = new MontureDAO();
                ClientDAO clientDAO = new ClientDAO();
                CommandeDAO commandeDAO = new CommandeDAO();

                if (montureDAO.count() > 0 || clientDAO.count() > 0) {
                        LOGGER.info("[Opticien] Données déjà présentes en base (aucune réinsertion).");
                        return;
                }

                LOGGER.info("[Opticien] Insertion des données de démonstration (clients, montures, commandes)...");

                // 1. Cinq clients réalistes (mot de passe de démonstration haché)
                String demoHash = PasswordUtil.hash("Opticien2026!");
                Client c1 = clientDAO.save(new Client("Radouane", "EL-ASRI", "radouane.elasri@opticien.ma",
                                demoHash, "06 12 34 56 78", "14 Avenue Mohammed V, Fès"));
                Client c2 = clientDAO.save(new Client("Bennani", "Youssef", "youssef.bennani@opticien.ma",
                                PasswordUtil.hash("Opticien2026!"), "06 23 45 67 89",
                                "28 Boulevard Zerktouni, Casablanca"));
                Client c3 = clientDAO.save(new Client("Tazi", "Nadia", "nadia.tazi@opticien.ma",
                                PasswordUtil.hash("Opticien2026!"), "06 34 56 78 90", "7 Rue Oued Ziz, Rabat"));
                clientDAO.save(new Client("Idrissi", "Karim", "karim.idrissi@opticien.ma",
                                PasswordUtil.hash("Opticien2026!"), "06 45 67 89 01",
                                "52 Avenue Hassan II, Marrakech"));
                clientDAO.save(new Client("Berrada", "Amina", "amina.berrada@opticien.ma",
                                PasswordUtil.hash("Opticien2026!"), "06 56 78 90 12", "19 Boulevard Pasteur, Tanger"));

                // 2. Onze montures (10 disponibles + 1 en rupture pour les tests de
                // disponibilité)
                List<Monture> montures = List.of(
                                new Monture("POL-201", "Polaroid", "Classic Slim",
                                                "Monture légère en polycarbonate, confortable pour un port quotidien.",
                                                "Noir mat", new BigDecimal("490.00"), "polaroid.svg", true),
                                new Monture("VOG-5312", "Vogue", "Minimal Round",
                                                "Forme ronde fine en acétate léger aux finitions dorées.",
                                                "Écaille dorée", new BigDecimal("680.00"), "vogue.svg", true),
                                new Monture("CAR-1124", "Carrera", "Urban Fit",
                                                "Monture rectangulaire dynamique avec branches ergonomiques.",
                                                "Bleu marine", new BigDecimal("850.00"), "carrera.svg", true),
                                new Monture("LAC-2840", "Lacoste", "Heritage Square",
                                                "Design carré intemporel en acétate premium avec charnières flexibles.",
                                                "Vert foncé", new BigDecimal("990.00"), "lacoste.svg", true),
                                new Monture("RB-5228", "Ray-Ban", "Wayfarer Optical",
                                                "Silhouette emblématique revisitée pour verres unifocaux ou progressifs.",
                                                "Noir brillant", new BigDecimal("1290.00"), "wayfarer.svg", true),
                                new Monture("OAK-8156", "Oakley", "Holbrook RX",
                                                "Monture ultra-résistante en O-Matter adaptée aux fortes corrections.",
                                                "Gris titane", new BigDecimal("1390.00"), "oakley.svg", true),
                                new Monture("RB-5154", "Ray-Ban", "Clubmaster",
                                                "Ligne rétro-chic associant acétate supérieur et cerclage métal fin.",
                                                "Noir & Or", new BigDecimal("1490.00"), "clubmaster.svg", true),
                                new Monture("BOS-1380", "Boss", "Executive Titanium",
                                                "Alliage titane hypoallergénique ultra-léger au style professionnel.",
                                                "Argent brossé", new BigDecimal("1690.00"), "boss.svg", true),
                                new Monture("PER-3007", "Persol", "Cellor Vintage",
                                                "Artisanat italien avec système de branches flexibles Meflecto.",
                                                "Havane", new BigDecimal("1950.00"), "persol.svg", true),
                                new Monture("TF-5634", "Tom Ford", "Blue Block Luxe",
                                                "Monture haute finition livrée prête pour traitement anti-lumière bleue.",
                                                "Noir & Or rose", new BigDecimal("2450.00"), "tomford.svg", true),
                                new Monture("GUC-0912", "Gucci", "Atelier Collector",
                                                "Édition limitée temporairement en rupture de stock.",
                                                "Or antique", new BigDecimal("2890.00"), "gucci.svg", false));
                for (Monture m : montures) {
                        montureDAO.save(m);
                }

                Monture mClubmaster = montures.get(6);
                Monture mWayfarer = montures.get(4);
                Monture mLacoste = montures.get(3);
                Monture mBoss = montures.get(7);
                Monture mVogue = montures.get(1);

                LocalDate aujourdhui = LocalDate.now();
                LocalDateTime maintenant = LocalDateTime.now().withSecond(0).withNano(0);

                // 3. Cinq commandes de démonstration couvrant les 5 statuts de fabrication
                // Commande 1 (Radouane EL-ASRI) : COMMANDE_PRETE (les 5 étapes horodatées)
                Ordonnance ord1 = new Ordonnance(
                                new BigDecimal("-1.75"), new BigDecimal("-0.50"), 90,
                                new BigDecimal("-1.50"), new BigDecimal("-0.25"), 85,
                                aujourdhui.minusMonths(2), aujourdhui.plusMonths(10), "Dr. Karim Mansouri");
                Commande cmd1 = new Commande("CMD-2026-0001", c1, mClubmaster, ord1, maintenant.minusDays(8));
                cmd1.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, maintenant.minusDays(7).plusHours(2));
                cmd1.avancerEtape(StatutFabrication.MONTAGE_EN_COURS, maintenant.minusDays(5).plusHours(1));
                cmd1.avancerEtape(StatutFabrication.CONTROLE_QUALITE, maintenant.minusDays(3).plusHours(3));
                cmd1.avancerEtape(StatutFabrication.COMMANDE_PRETE, maintenant.minusDays(2));
                commandeDAO.save(cmd1);

                // Commande 2 (Radouane EL-ASRI) : MONTAGE_EN_COURS (3 étapes horodatées)
                Ordonnance ord2 = new Ordonnance(
                                new BigDecimal("-1.75"), new BigDecimal("-0.50"), 90,
                                new BigDecimal("-1.50"), new BigDecimal("-0.25"), 85,
                                aujourdhui.minusMonths(1), aujourdhui.plusMonths(11), "Dr. Karim Mansouri");
                Commande cmd2 = new Commande("CMD-2026-0002", c1, mLacoste, ord2, maintenant.minusDays(4));
                cmd2.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, maintenant.minusDays(3).plusHours(1));
                cmd2.avancerEtape(StatutFabrication.MONTAGE_EN_COURS, maintenant.minusDays(1).plusHours(2));
                commandeDAO.save(cmd2);

                // Commande 3 (Radouane EL-ASRI) : VERRES_EN_FABRICATION (2 étapes horodatées)
                Ordonnance ord3 = new Ordonnance(
                                new BigDecimal("-1.25"), BigDecimal.ZERO, null,
                                new BigDecimal("-1.00"), BigDecimal.ZERO, null,
                                aujourdhui.minusWeeks(3), aujourdhui.plusMonths(11), "Dr. Sofia Lahlou");
                Commande cmd3 = new Commande("CMD-2026-0003", c1, mWayfarer, ord3, maintenant.minusDays(2));
                cmd3.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, maintenant.minusDays(1));
                commandeDAO.save(cmd3);

                // Commande 4 (Youssef Bennani) : CONTROLE_QUALITE (4 étapes horodatées)
                Ordonnance ord4 = new Ordonnance(
                                new BigDecimal("+1.25"), new BigDecimal("-0.75"), 180,
                                new BigDecimal("+1.50"), new BigDecimal("-0.50"), 175,
                                aujourdhui.minusMonths(3), aujourdhui.plusMonths(9), "Dr. Hicham Chraibi");
                Commande cmd4 = new Commande("CMD-2026-0004", c2, mBoss, ord4, maintenant.minusDays(6));
                cmd4.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, maintenant.minusDays(5));
                cmd4.avancerEtape(StatutFabrication.MONTAGE_EN_COURS, maintenant.minusDays(3));
                cmd4.avancerEtape(StatutFabrication.CONTROLE_QUALITE, maintenant.minusDays(1));
                commandeDAO.save(cmd4);

                // Commande 5 (Nadia Tazi) : COMMANDE_ENREGISTREE (1 étape horodatée)
                Ordonnance ord5 = new Ordonnance(
                                new BigDecimal("-2.50"), new BigDecimal("-1.00"), 45,
                                new BigDecimal("-2.25"), new BigDecimal("-0.75"), 50,
                                aujourdhui.minusDays(10), aujourdhui.plusMonths(12), "Dr. Sofia Lahlou");
                Commande cmd5 = new Commande("CMD-2026-0005", c3, mVogue, ord5, maintenant.minusHours(5));
                commandeDAO.save(cmd5);

                LOGGER.info("[Opticien] Jeu de données initialisé : "
                                + clientDAO.count() + " clients, "
                                + montureDAO.count() + " montures, "
                                + commandeDAO.count() + " commandes.");
        }
}
