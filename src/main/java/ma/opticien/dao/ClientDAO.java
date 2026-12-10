package ma.opticien.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import ma.opticien.model.Client;
import ma.opticien.util.JPAUtil;

import java.util.List;
import java.util.Optional;

/**
 * DAO JPA pour l'entité {@link Client}.
 */
public class ClientDAO {

    /**
     * Recherche un client par son adresse e-mail via une requête JPQL paramétrée
     * et {@code getSingleResult()} (avec gestion propre de {@link NoResultException} pour F5).
     */
    public Optional<Client> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Client> query = em.createQuery(
                    "SELECT c FROM Client c WHERE LOWER(c.email) = LOWER(:email)",
                    Client.class);
            query.setParameter("email", email.trim());
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche un client par son identifiant primaire via {@code EntityManager.find()}.
     */
    public Client findById(Long id) {
        if (id == null) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Client.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Retourne la liste de tous les clients triés par nom et prénom.
     */
    public List<Client> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Client c ORDER BY c.nom ASC, c.prenom ASC", Client.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Persiste un nouveau client dans une transaction explicite avec rollback en cas d'erreur.
     */
    public Client save(Client client) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(client);
            tx.commit();
            return client;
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
     * Compte le nombre total de clients en base.
     */
    public long count() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
