package ma.opticien.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entité JPA représentant une commande de lunettes passée par un {@link Client}
 * pour une {@link Monture} donnée, accompagnée de son {@link Ordonnance} embarquée
 * et de l'horodatage de chaque étape de fabrication.
 */
@Entity
@Table(
    name = "COMMANDE",
    uniqueConstraints = @UniqueConstraint(name = "uk_commande_reference", columnNames = "reference")
)
public class Commande implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_FR = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false, length = 50)
    private String reference;

    @Column(name = "date_commande", nullable = false)
    private LocalDateTime dateCommande;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 40)
    private StatutFabrication statut;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "monture_id", nullable = false)
    private Monture monture;

    @Embedded
    private Ordonnance ordonnance;

    // --- Horodatage des étapes de fabrication (historique conservé) ---
    @Column(name = "date_enregistrement", nullable = false)
    private LocalDateTime dateEnregistrement;

    @Column(name = "date_verres_fabrication")
    private LocalDateTime dateVerresEnFabrication;

    @Column(name = "date_montage")
    private LocalDateTime dateMontageEnCours;

    @Column(name = "date_controle_qualite")
    private LocalDateTime dateControleQualite;

    @Column(name = "date_commande_prete")
    private LocalDateTime dateCommandePrete;

    public Commande() {
    }

    /**
     * Crée une commande initialisée à la première étape {@link StatutFabrication#COMMANDE_ENREGISTREE}.
     */
    public Commande(String reference, Client client, Monture monture, Ordonnance ordonnance, LocalDateTime dateCreation) {
        LocalDateTime horodatage = dateCreation != null ? dateCreation : LocalDateTime.now();
        this.reference = reference;
        this.client = client;
        this.monture = monture;
        this.ordonnance = ordonnance;
        this.dateCommande = horodatage;
        this.statut = StatutFabrication.COMMANDE_ENREGISTREE;
        this.dateEnregistrement = horodatage;
    }

    /**
     * Fait progresser la commande vers une étape ultérieure tout en conservant
     * intact l'horodatage de toutes les étapes précédentes.
     */
    public void avancerEtape(StatutFabrication nouvelleEtape, LocalDateTime horodatage) {
        if (nouvelleEtape == null) {
            throw new IllegalArgumentException("Le statut de fabrication est obligatoire.");
        }
        LocalDateTime dateEtape = horodatage != null ? horodatage : LocalDateTime.now();
        if (this.statut != null && nouvelleEtape.getOrdre() < this.statut.getOrdre()) {
            throw new IllegalStateException(
                    "Impossible de revenir en arrière de " + this.statut + " vers " + nouvelleEtape);
        }
        this.statut = nouvelleEtape;
        switch (nouvelleEtape) {
            case COMMANDE_ENREGISTREE -> {
                if (this.dateEnregistrement == null) {
                    this.dateEnregistrement = dateEtape;
                }
            }
            case VERRES_EN_FABRICATION -> {
                if (this.dateVerresEnFabrication == null) {
                    this.dateVerresEnFabrication = dateEtape;
                }
            }
            case MONTAGE_EN_COURS -> {
                if (this.dateMontageEnCours == null) {
                    this.dateMontageEnCours = dateEtape;
                }
            }
            case CONTROLE_QUALITE -> {
                if (this.dateControleQualite == null) {
                    this.dateControleQualite = dateEtape;
                }
            }
            case COMMANDE_PRETE -> {
                if (this.dateCommandePrete == null) {
                    this.dateCommandePrete = dateEtape;
                }
            }
        }
    }

    /**
     * Retourne la date d'horodatage associée à une étape donnée (ou {@code null} si non encore atteinte).
     */
    public LocalDateTime getDatePourEtape(StatutFabrication etape) {
        if (etape == null) {
            return null;
        }
        return switch (etape) {
            case COMMANDE_ENREGISTREE -> dateEnregistrement;
            case VERRES_EN_FABRICATION -> dateVerresEnFabrication;
            case MONTAGE_EN_COURS -> dateMontageEnCours;
            case CONTROLE_QUALITE -> dateControleQualite;
            case COMMANDE_PRETE -> dateCommandePrete;
        };
    }

    @PrePersist
    @PreUpdate
    private void validerAvantPersistance() {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence de commande est obligatoire.");
        }
        if (client == null) {
            throw new IllegalArgumentException("Une commande doit être associée à un client.");
        }
        if (monture == null) {
            throw new IllegalArgumentException("Une commande doit être associée à une monture.");
        }
        if (ordonnance == null) {
            throw new IllegalArgumentException("Une commande ne peut être enregistrée sans ordonnance.");
        }
        if (dateCommande == null) {
            dateCommande = LocalDateTime.now();
        }
        if (statut == null) {
            statut = StatutFabrication.COMMANDE_ENREGISTREE;
        }
        if (dateEnregistrement == null) {
            dateEnregistrement = dateCommande;
        }
        this.reference = reference.trim();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public StatutFabrication getStatut() {
        return statut;
    }

    public void setStatut(StatutFabrication statut) {
        this.statut = statut;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Monture getMonture() {
        return monture;
    }

    public void setMonture(Monture monture) {
        this.monture = monture;
    }

    public Ordonnance getOrdonnance() {
        return ordonnance;
    }

    public void setOrdonnance(Ordonnance ordonnance) {
        this.ordonnance = ordonnance;
    }

    public LocalDateTime getDateEnregistrement() {
        return dateEnregistrement;
    }

    public void setDateEnregistrement(LocalDateTime dateEnregistrement) {
        this.dateEnregistrement = dateEnregistrement;
    }

    public LocalDateTime getDateVerresEnFabrication() {
        return dateVerresEnFabrication;
    }

    public void setDateVerresEnFabrication(LocalDateTime dateVerresEnFabrication) {
        this.dateVerresEnFabrication = dateVerresEnFabrication;
    }

    public LocalDateTime getDateMontageEnCours() {
        return dateMontageEnCours;
    }

    public void setDateMontageEnCours(LocalDateTime dateMontageEnCours) {
        this.dateMontageEnCours = dateMontageEnCours;
    }

    public LocalDateTime getDateControleQualite() {
        return dateControleQualite;
    }

    public void setDateControleQualite(LocalDateTime dateControleQualite) {
        this.dateControleQualite = dateControleQualite;
    }

    public LocalDateTime getDateCommandePrete() {
        return dateCommandePrete;
    }

    public void setDateCommandePrete(LocalDateTime dateCommandePrete) {
        this.dateCommandePrete = dateCommandePrete;
    }

    public String getDateCommandeFormatee() {
        return formater(dateCommande);
    }

    public String getDateEnregistrementFormatee() {
        return formater(dateEnregistrement);
    }

    public String getDateVerresEnFabricationFormatee() {
        return formater(dateVerresEnFabrication);
    }

    public String getDateMontageEnCoursFormatee() {
        return formater(dateMontageEnCours);
    }

    public String getDateControleQualiteFormatee() {
        return formater(dateControleQualite);
    }

    public String getDateCommandePreteFormatee() {
        return formater(dateCommandePrete);
    }

    private static String formater(LocalDateTime dt) {
        return dt != null ? dt.format(FORMAT_FR) : "—";
    }

    @Override
    public String toString() {
        return "Commande{id=" + id + ", reference='" + reference + '\'' +
                ", statut=" + statut + ", dateCommande=" + dateCommande + '}';
    }
}
