package ma.opticien.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Classe utilitaire centralisant la gestion de l'{@link EntityManagerFactory} JPA
 * pour l'unité de persistance {@code opticienPU}.
 * <p>
 * Un seul {@code EntityManagerFactory} est créé par application (thread-safe),
 * tandis que chaque opération métier / DAO ouvre puis ferme son propre {@link EntityManager}
 * dans un bloc {@code finally}.
 * </p>
 */
public final class JPAUtil {

    public static final String PERSISTENCE_UNIT_NAME = "opticienPU";

    private static volatile EntityManagerFactory emf;

    private JPAUtil() {
    }

    /**
     * Initialise l'{@link EntityManagerFactory} si ce n'est pas déjà fait.
     */
    public static synchronized void init() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        }
    }

    /**
     * Permet d'injecter une {@link EntityManagerFactory} dédiée (ex. tests d'intégration).
     */
    public static synchronized void setEntityManagerFactory(EntityManagerFactory customEmf) {
        emf = customEmf;
    }

    /**
     * Ouvre un nouvel {@link EntityManager}. L'appelant DOIT le fermer dans un bloc {@code finally}.
     */
    public static EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            init();
        }
        return emf.createEntityManager();
    }

    /**
     * Indique si l'{@link EntityManagerFactory} est active.
     */
    public static boolean isOpen() {
        return emf != null && emf.isOpen();
    }

    /**
     * Ferme proprement l'{@link EntityManagerFactory} à l'arrêt de l'application.
     */
    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
