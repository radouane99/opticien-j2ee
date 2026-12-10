package ma.opticien.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import ma.opticien.model.Commande;
import ma.opticien.util.JPAUtil;

import java.util.List;

/**
 * DAO JPA pour l'entité {@link Commande}.
 * Gère la persistance transactionnelle ({@code persist}, {@code merge}, {@code rollback})
 * et la consultation par identifiant ({@code find}) ou par client (JPQL paramétrée).
 */
public class CommandeDAO {

    /**
     * Persiste une nouvelle commande dans une transaction explicite avec rollback en cas d'erreur (F3).
     */
    public Commande save(Commande commande) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(commande);
            tx.commit();
            return commande;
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
     * Recherche une commande par son identifiant primaire via {@code EntityManager.find()} (F4).
     */
    public Commande findById(Long id) {
        if (id == null) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Commande.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Retourne les commandes appartenant à un client donné, de la plus récente à la plus ancienne.
     */
    public List<Commande> findByClientId(Long clientId) {
        if (clientId == null) {
            return List.of();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Commande> query = em.createQuery(
                    "SELECT c FROM Commande c WHERE c.client.id = :clientId ORDER BY c.dateCommande DESC",
                    Commande.class);
            query.setParameter("clientId", clientId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Met à jour une commande existante (ex. avancement d'une étape de fabrication) dans une transaction.
     */
    public Commande update(Commande commande) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Commande merged = em.merge(commande);
            tx.commit();
            return merged;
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
     * Compte le nombre total de commandes en base.
     */
    public long count() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM Commande c", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
