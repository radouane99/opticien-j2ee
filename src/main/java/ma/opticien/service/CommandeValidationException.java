package ma.opticien.service;

import java.util.List;

/**
 * Exception métier levée lorsqu'une commande ne respecte pas les règles de validation
 * (ordonnance invalide/expirée, monture indisponible, etc.).
 */
public class CommandeValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<String> erreurs;

    public CommandeValidationException(List<String> erreurs) {
        super(erreurs != null && !erreurs.isEmpty() ? String.join(" ", erreurs) : "Erreur de validation.");
        this.erreurs = erreurs != null ? List.copyOf(erreurs) : List.of();
    }

    public List<String> getErreurs() {
        return erreurs;
    }
}
