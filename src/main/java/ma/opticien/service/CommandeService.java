package ma.opticien.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import ma.opticien.dao.CommandeDAO;
import ma.opticien.model.Client;
import ma.opticien.model.Commande;
import ma.opticien.model.Monture;
import ma.opticien.model.Ordonnance;
import ma.opticien.model.StatutFabrication;
import ma.opticien.util.JPAUtil;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

/**
 * Service métier de gestion des commandes de lunettes (F3 et F4).
 * <p>
 * Garantit qu'aucune commande n'est créée sans :
 * <ol>
 *   <li>Un client authentifié identifié par sa session serveur.</li>
 *   <li>Une monture existante et disponible dans le catalogue.</li>
 *   <li>Une ordonnance valide vérifiée par {@link OrdonnanceValidationService}.</li>
 *   <li>Une transaction JPA atomique avec {@code persist()}, {@code commit()} et {@code rollback()}.</li>
 * </ol>
 * </p>
 */
public class CommandeService {

    private final OrdonnanceValidationService validationService;
    private final CommandeDAO commandeDAO;

    public CommandeService() {
        this(new OrdonnanceValidationService(), new CommandeDAO());
    }

    public CommandeService(OrdonnanceValidationService validationService, CommandeDAO commandeDAO) {
        this.validationService = validationService;
        this.commandeDAO = commandeDAO;
    }

    /**
     * Crée et persiste une commande dans une transaction explicite.
     *
     * @param clientIdSession identifiant du client issu exclusivement de la {@code HttpSession}
     * @param montureId       identifiant de la monture choisie
     * @param ordonnance      ordonnance saisie par le client
     * @return la commande persistée avec son identifiant généré
     * @throws CommandeValidationException si une règle métier échoue
     */
    public Commande creerCommande(Long clientIdSession, Long montureId, Ordonnance ordonnance) {
        if (clientIdSession == null) {
            throw new CommandeValidationException(List.of("Vous devez être connecté pour passer une commande."));
        }
        if (montureId == null) {
            throw new CommandeValidationException(List.of("Veuillez sélectionner une monture dans le catalogue."));
        }

        List<String> erreursOrdonnance = validationService.valider(ordonnance);
        if (!erreursOrdonnance.isEmpty()) {
            throw new CommandeValidationException(erreursOrdonnance);
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Client client = em.find(Client.class, clientIdSession);
            if (client == null) {
                throw new CommandeValidationException(List.of("Compte client introuvable. Veuillez vous reconnecter."));
            }

            Monture monture = em.find(Monture.class, montureId);
            if (monture == null) {
                throw new CommandeValidationException(List.of("La monture demandée n'existe pas dans le catalogue."));
            }
            if (!monture.isDisponible()) {
                throw new CommandeValidationException(List.of(
                        "La monture " + monture.getMarque() + " " + monture.getModele()
                                + " est actuellement indisponible à la commande."));
            }

            String reference = genererReference();
            Commande commande = new Commande(reference, client, monture, ordonnance, LocalDateTime.now());
            em.persist(commande);

            tx.commit();
            return commande;
        } catch (CommandeValidationException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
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
     * Charge une commande par son identifiant via {@code EntityManager.find()} (F4).
     */
    public Commande trouverParId(Long commandeId) {
        return commandeDAO.findById(commandeId);
    }

    /**
     * Retourne toutes les commandes d'un client donné.
     */
    public List<Commande> listerParClient(Long clientId) {
        return commandeDAO.findByClientId(clientId);
    }

    /**
     * Fait progresser une commande vers une étape ultérieure en horodatant la transition.
     */
    public Commande avancerFabrication(Long commandeId, StatutFabrication nouvelleEtape) {
        Commande commande = commandeDAO.findById(commandeId);
        if (commande == null) {
            throw new IllegalArgumentException("Commande introuvable : " + commandeId);
        }
        commande.avancerEtape(nouvelleEtape, LocalDateTime.now());
        return commandeDAO.update(commande);
    }

    private String genererReference() {
        String suffixe = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "CMD-" + Year.now().getValue() + "-" + suffixe;
    }
}
