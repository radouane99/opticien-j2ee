package ma.opticien.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant une monture de lunettes proposée dans le catalogue.
 * <p>
 * Relation : une monture peut apparaître dans plusieurs commandes ({@code 1 — N}).
 * </p>
 */
@Entity
@Table(
    name = "MONTURE",
    uniqueConstraints = @UniqueConstraint(name = "uk_monture_reference", columnNames = "reference")
)
public class Monture implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", nullable = false, length = 50)
    private String reference;

    @Column(name = "marque", nullable = false, length = 80)
    private String marque;

    @Column(name = "modele", nullable = false, length = 100)
    private String modele;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "couleur", length = 50)
    private String couleur;

    @Column(name = "prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(name = "image", length = 255)
    private String image;

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    @OneToMany(mappedBy = "monture", fetch = FetchType.LAZY)
    private List<Commande> commandes = new ArrayList<>();

    public Monture() {
    }

    public Monture(String reference, String marque, String modele, String description,
                   String couleur, BigDecimal prix, String image, boolean disponible) {
        this.reference = reference;
        this.marque = marque;
        this.modele = modele;
        this.description = description;
        this.couleur = couleur;
        setPrix(prix);
        this.image = image;
        this.disponible = disponible;
    }

    @PrePersist
    @PreUpdate
    private void validerAvantPersistance() {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence de la monture est obligatoire.");
        }
        if (marque == null || marque.isBlank()) {
            throw new IllegalArgumentException("La marque de la monture est obligatoire.");
        }
        if (modele == null || modele.isBlank()) {
            throw new IllegalArgumentException("Le modèle de la monture est obligatoire.");
        }
        if (prix == null || prix.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le prix de la monture doit être strictement positif.");
        }
        this.reference = reference.trim();
        this.marque = marque.trim();
        this.modele = modele.trim();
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

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        if (prix != null && prix.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le prix de la monture doit être strictement positif.");
        }
        this.prix = prix;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public List<Commande> getCommandes() {
        return commandes;
    }

    public void setCommandes(List<Commande> commandes) {
        this.commandes = commandes;
    }

    @Override
    public String toString() {
        return "Monture{id=" + id + ", reference='" + reference + '\'' +
                ", marque='" + marque + '\'' + ", modele='" + modele + '\'' +
                ", prix=" + prix + ", disponible=" + disponible + '}';
    }
}
