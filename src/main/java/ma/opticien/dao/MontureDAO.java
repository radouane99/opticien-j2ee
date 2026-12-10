package ma.opticien.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import ma.opticien.model.Monture;
import ma.opticien.util.JPAUtil;

import java.math.BigDecimal;
import java.util.List;

/**
 * DAO JPA pour l'entité {@link Monture}.
 * Utilise des requêtes JPQL paramétrées et ferme systématiquement son {@link EntityManager}.
 */
public class MontureDAO {

    /**
     * Retourne toutes les montures enregistrées, triées par prix croissant puis marque.
     */
    public List<Monture> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Monture> query = em.createQuery(
                    "SELECT m FROM Monture m ORDER BY m.prix ASC, m.marque ASC",
                    Monture.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les montures disponibles à la commande (catalogue F1), triées par prix croissant.
     */
    public List<Monture> findDisponibles() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Monture> query = em.createQuery(
                    "SELECT m FROM Monture m WHERE m.disponible = true ORDER BY m.prix ASC, m.marque ASC",
                    Monture.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les montures disponibles dont le prix est inférieur ou égal au maximum donné (filtre F2).
     */
    public List<Monture> findByPrixMax(BigDecimal max) {
        if (max == null || max.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le prix maximum doit être strictement positif.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Monture> query = em.createQuery(
                    "SELECT m FROM Monture m WHERE m.disponible = true AND m.prix <= :max " +
                    "ORDER BY m.prix ASC, m.marque ASC",
                    Monture.class);
            query.setParameter("max", max);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche une monture par son identifiant primaire via {@code EntityManager.find()}.
     */
    public Monture findById(Long id) {
        if (id == null) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Monture.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Persiste une nouvelle monture dans une transaction explicite avec rollback en cas d'erreur.
     */
    public Monture save(Monture monture) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(monture);
            tx.commit();
            return monture;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Compte le nombre total de montures en base.
     */
    public long count() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(m) FROM Monture m", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
