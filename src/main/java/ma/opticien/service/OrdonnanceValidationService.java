package ma.opticien.service;

import ma.opticien.model.Ordonnance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service métier de validation d'une {@link Ordonnance} ophtalmologique.
 * <p>
 * Une commande ne peut être créée que si toutes les règles suivantes sont satisfaites :
 * <ul>
 *   <li>Présence des corrections sphériques pour chaque œil (OD et OG).</li>
 *   <li>Cohérence des valeurs optiques : sphère ∈ [-20 ; +20], cylindre ∈ [-10 ; +10],
 *       axe ∈ [0 ; 180] (obligatoire si un cylindre non nul est indiqué).</li>
 *   <li>Date de prescription renseignée et non future.</li>
 *   <li>Date de validité renseignée, postérieure ou égale à la date de prescription et non expirée.</li>
 *   <li>Ancienneté maximale configurable pour la démonstration (par défaut 12 mois ;
 *       cette durée est un paramètre applicatif de démonstration et non une règle médicale réglementaire).</li>
 * </ul>
 * </p>
 */
public class OrdonnanceValidationService {

    public static final BigDecimal SPHERE_MIN = new BigDecimal("-20.00");
    public static final BigDecimal SPHERE_MAX = new BigDecimal("20.00");
    public static final BigDecimal CYLINDRE_MIN = new BigDecimal("-10.00");
    public static final BigDecimal CYLINDRE_MAX = new BigDecimal("10.00");
    public static final int AXE_MIN = 0;
    public static final int AXE_MAX = 180;
    public static final int DUREE_MAX_DEFAUT_MOIS = 12;

    private final int dureeMaxValiditeMois;

    public OrdonnanceValidationService() {
        this(DUREE_MAX_DEFAUT_MOIS);
    }

    /**
     * Permet de configurer la durée maximale d'ancienneté admise (en mois) pour la démonstration.
     */
    public OrdonnanceValidationService(int dureeMaxValiditeMois) {
        if (dureeMaxValiditeMois <= 0) {
            throw new IllegalArgumentException("La durée maximale de validité doit être positive.");
        }
        this.dureeMaxValiditeMois = dureeMaxValiditeMois;
    }

    public int getDureeMaxValiditeMois() {
        return dureeMaxValiditeMois;
    }

    /**
     * Valide l'ordonnance à la date du jour et retourne la liste des erreurs constatées
     * (liste vide si l'ordonnance est valide).
     */
    public List<String> valider(Ordonnance ordonnance) {
        return valider(ordonnance, LocalDate.now());
    }

    /**
     * Valide l'ordonnance à une date de référence donnée (facilite les tests unitaires).
     */
    public List<String> valider(Ordonnance ordonnance, LocalDate dateReference) {
        List<String> erreurs = new ArrayList<>();
        LocalDate aujourdhui = dateReference != null ? dateReference : LocalDate.now();

        if (ordonnance == null) {
            erreurs.add("Les informations de l'ordonnance sont obligatoires.");
            return erreurs;
        }

        // Validation œil droit (OD) et œil gauche (OG)
        validerOeil("Œil droit (OD)", ordonnance.getSphereOd(), ordonnance.getCylindreOd(),
                ordonnance.getAxeOd(), erreurs);
        validerOeil("Œil gauche (OG)", ordonnance.getSphereOg(), ordonnance.getCylindreOg(),
                ordonnance.getAxeOg(), erreurs);

        // Validation des dates de prescription et de validité
        LocalDate datePrescription = ordonnance.getDatePrescription();
        LocalDate dateValidite = ordonnance.getDateValidite();

        if (datePrescription == null) {
            erreurs.add("La date de prescription est obligatoire.");
        } else {
            if (datePrescription.isAfter(aujourdhui)) {
                erreurs.add("La date de prescription ne peut pas être postérieure à aujourd'hui.");
            }
            if (datePrescription.plusMonths(dureeMaxValiditeMois).isBefore(aujourdhui)) {
                erreurs.add("L'ordonnance a dépassé la durée maximale configurée de "
                        + dureeMaxValiditeMois + " mois depuis la date de prescription.");
            }
        }

        if (dateValidite == null) {
            erreurs.add("La date de fin de validité de l'ordonnance est obligatoire.");
        } else {
            if (datePrescription != null && dateValidite.isBefore(datePrescription)) {
                erreurs.add("La date de validité ne peut pas être antérieure à la date de prescription.");
            }
            if (dateValidite.isBefore(aujourdhui)) {
                erreurs.add("L'ordonnance est expirée (date de validité dépassée).");
            }
        }

        return erreurs;
    }

    private void validerOeil(String libelleOeil, BigDecimal sphere, BigDecimal cylindre,
                             Integer axe, List<String> erreurs) {
        if (sphere == null) {
            erreurs.add(libelleOeil + " : la valeur de sphère (SPH) est obligatoire.");
        } else if (sphere.compareTo(SPHERE_MIN) < 0 || sphere.compareTo(SPHERE_MAX) > 0) {
            erreurs.add(libelleOeil + " : la sphère (SPH) doit être comprise entre -20.00 et +20.00.");
        }

        boolean aCylindreNonNul = false;
        if (cylindre != null) {
            if (cylindre.compareTo(CYLINDRE_MIN) < 0 || cylindre.compareTo(CYLINDRE_MAX) > 0) {
                erreurs.add(libelleOeil + " : le cylindre (CYL) doit être compris entre -10.00 et +10.00.");
            }
            aCylindreNonNul = cylindre.compareTo(BigDecimal.ZERO) != 0;
        }

        if (aCylindreNonNul && axe == null) {
            erreurs.add(libelleOeil + " : l'axe (AXE, 0° à 180°) est obligatoire lorsqu'un cylindre non nul est indiqué.");
        }
        if (axe != null && (axe < AXE_MIN || axe > AXE_MAX)) {
            erreurs.add(libelleOeil + " : l'axe (AXE) doit être compris entre 0 et 180 degrés.");
        }
    }
}
