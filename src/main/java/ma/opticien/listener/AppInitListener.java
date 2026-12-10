package ma.opticien.listener;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.opticien.dao.ClientDAO;
import ma.opticien.dao.CommandeDAO;
import ma.opticien.dao.MontureDAO;
import ma.opticien.model.Client;
import ma.opticien.model.Commande;
import ma.opticien.model.Monture;
import ma.opticien.util.DataSeeder;
import ma.opticien.util.JPAUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Écouteur du cycle de vie de l'application web.
 * <p>
 * Au démarrage sur WildFly :
 * <ol>
 *   <li>Initialise l'{@code EntityManagerFactory} JPA ({@code opticienPU}).</li>
 *   <li>Vérifie les tables H2 ({@code CLIENT}, {@code COMMANDE}, {@code MONTURE}).</li>
 *   <li>Insère le jeu de données de démonstration si la base est vide.</li>
 *   <li>Exécute une vérification rapide des requêtes DAO/JPQL.</li>
 * </ol>
 * </p>
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(AppInitListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOGGER.info("[Opticien] Initialisation de JPA (opticienPU) sur java:jboss/datasources/ExampleDS...");
        JPAUtil.init();

        EntityManager em = JPAUtil.getEntityManager();
        try {
            @SuppressWarnings("unchecked")
            List<String> tables = em.createNativeQuery(
                    "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES " +
                    "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME IN ('MONTURE', 'CLIENT', 'COMMANDE') " +
                    "ORDER BY TABLE_NAME")
                    .getResultList();
            LOGGER.info("[Opticien] Tables JPA vérifiées dans H2 : " + tables);
        } finally {
            em.close();
        }

        // Peuplement idempotent des données de démonstration
        DataSeeder.seedIfEmpty();

        // Vérification fonctionnelle des DAO et requêtes JPQL paramétrées
        MontureDAO montureDAO = new MontureDAO();
        ClientDAO clientDAO = new ClientDAO();
        CommandeDAO commandeDAO = new CommandeDAO();

        List<Monture> disponibles = montureDAO.findDisponibles();
        List<Monture> sous1200 = montureDAO.findByPrixMax(new BigDecimal("1200.00"));
        Optional<Client> demoClient = clientDAO.findByEmail("client@opticien.ma");
        List<Commande> commandesDemo = demoClient
                .map(c -> commandeDAO.findByClientId(c.getId()))
                .orElse(List.of());

        LOGGER.info("[Opticien][CP3] Vérification DAO/JPQL -> montures disponibles=" + disponibles.size()
                + ", prix<=1200=" + sous1200.size()
                + ", client démo trouvé=" + demoClient.isPresent()
                + ", commandes du client démo=" + commandesDemo.size());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("[Opticien] Fermeture de l'EntityManagerFactory JPA...");
        JPAUtil.close();
    }
}
