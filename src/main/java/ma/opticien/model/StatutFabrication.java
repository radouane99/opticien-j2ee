package ma.opticien.model;

/**
 * Étapes chronologiques du cycle de fabrication d'une paire de lunettes.
 * Chaque étape est horodatée dans l'entité {@link Commande}.
 */
public enum StatutFabrication {

    COMMANDE_ENREGISTREE("Commande enregistrée", 1),
    VERRES_EN_FABRICATION("Verres en fabrication", 2),
    MONTAGE_EN_COURS("Montage en cours", 3),
    CONTROLE_QUALITE("Contrôle qualité", 4),
    COMMANDE_PRETE("Commande prête", 5);

    private final String libelle;
    private final int ordre;

    StatutFabrication(String libelle, int ordre) {
        this.libelle = libelle;
        this.ordre = ordre;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getOrdre() {
        return ordre;
    }
}
