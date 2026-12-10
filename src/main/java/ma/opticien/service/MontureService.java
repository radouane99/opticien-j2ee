package ma.opticien.service;

import ma.opticien.dao.MontureDAO;
import ma.opticien.model.Monture;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service métier gérant le catalogue des montures (F1) et le filtrage par prix maximum (F2).
 */
public class MontureService {

    private final MontureDAO montureDAO;

    public MontureService() {
        this(new MontureDAO());
    }

    public MontureService(MontureDAO montureDAO) {
        this.montureDAO = montureDAO;
    }

    /**
     * Retourne toutes les montures disponibles à la commande.
     */
    public List<Monture> listerDisponibles() {
        return montureDAO.findDisponibles();
    }

    /**
     * Valide et convertit la chaîne {@code max} fournie par l'utilisateur en {@link BigDecimal} strictement positif.
     *
     * @throws IllegalArgumentException si la valeur n'est pas un nombre décimal strictement positif.
     */
    public BigDecimal validerPrixMax(String maxParam) {
        if (maxParam == null || maxParam.isBlank()) {
            return null;
        }
        String normalise = maxParam.trim().replace(',', '.');
        try {
            BigDecimal valeur = new BigDecimal(normalise);
            if (valeur.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Le prix maximum doit être un nombre strictement positif (ex. 1200).");
            }
            return valeur;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Valeur de prix invalide : veuillez saisir un montant numérique positif (ex. 1200).");
        }
    }

    /**
     * Retourne les montures disponibles dont le prix est inférieur ou égal au maximum validé.
     */
    public List<Monture> filtrerParPrixMax(BigDecimal prixMax) {
        return montureDAO.findByPrixMax(prixMax);
    }

    /**
     * Recherche une monture par son identifiant.
     */
    public Monture trouverParId(Long id) {
        return montureDAO.findById(id);
    }
}
