package ma.opticien.listener;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.opticien.util.JPAUtil;

import java.util.List;
import java.util.logging.Logger;

/**
 * Écouteur du cycle de vie de l'application web.
 * <p>
 * Au démarrage sur WildFly, initialise l'{@code EntityManagerFactory} JPA ({@code opticienPU}),
 * ce qui déclenche la création/vérification des tables H2 ({@code MONTURE}, {@code CLIENT},
 * {@code COMMANDE}) via Hibernate, puis ferme proprement la fabrique à l'arrêt.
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
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("[Opticien] Fermeture de l'EntityManagerFactory JPA...");
        JPAUtil.close();
    }
}
