package ma.opticien.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Objet valeur embarqué ({@link Embeddable}) représentant l'ordonnance ophtalmologique
 * associée à une {@link Commande}.
 * <p>
 * Conformément au périmètre CP2 (uniquement 3 entités persistantes : Monture, Client, Commande),
 * l'ordonnance est stockée directement dans la table {@code COMMANDE}.
 * </p>
 */
@Embeddable
public class Ordonnance implements Serializable {

    private static final long serialVersionUID = 1L;

    // --- Œil droit (OD) ---
    @Column(name = "ord_sphere_od", nullable = false, precision = 5, scale = 2)
    private BigDecimal sphereOd;

    @Column(name = "ord_cylindre_od", precision = 5, scale = 2)
    private BigDecimal cylindreOd;

    @Column(name = "ord_axe_od")
    private Integer axeOd;

    // --- Œil gauche (OG) ---
    @Column(name = "ord_sphere_og", nullable = false, precision = 5, scale = 2)
    private BigDecimal sphereOg;

    @Column(name = "ord_cylindre_og", precision = 5, scale = 2)
    private BigDecimal cylindreOg;

    @Column(name = "ord_axe_og")
    private Integer axeOg;

    // --- Validité et prescripteur ---
    @Column(name = "ord_date_prescription", nullable = false)
    private LocalDate datePrescription;

    @Column(name = "ord_date_validite", nullable = false)
    private LocalDate dateValidite;

    @Column(name = "ord_prescripteur", length = 120)
    private String prescripteur;

    public Ordonnance() {
    }

    public Ordonnance(BigDecimal sphereOd, BigDecimal cylindreOd, Integer axeOd,
                      BigDecimal sphereOg, BigDecimal cylindreOg, Integer axeOg,
                      LocalDate datePrescription, LocalDate dateValidite, String prescripteur) {
        this.sphereOd = sphereOd;
        this.cylindreOd = cylindreOd;
        this.axeOd = axeOd;
        this.sphereOg = sphereOg;
        this.cylindreOg = cylindreOg;
        this.axeOg = axeOg;
        this.datePrescription = datePrescription;
        this.dateValidite = dateValidite;
        this.prescripteur = prescripteur;
    }

    public BigDecimal getSphereOd() {
        return sphereOd;
    }

    public void setSphereOd(BigDecimal sphereOd) {
        this.sphereOd = sphereOd;
    }

    public BigDecimal getCylindreOd() {
        return cylindreOd;
    }

    public void setCylindreOd(BigDecimal cylindreOd) {
        this.cylindreOd = cylindreOd;
    }

    public Integer getAxeOd() {
        return axeOd;
    }

    public void setAxeOd(Integer axeOd) {
        this.axeOd = axeOd;
    }

    public BigDecimal getSphereOg() {
        return sphereOg;
    }

    public void setSphereOg(BigDecimal sphereOg) {
        this.sphereOg = sphereOg;
    }

    public BigDecimal getCylindreOg() {
        return cylindreOg;
    }

    public void setCylindreOg(BigDecimal cylindreOg) {
        this.cylindreOg = cylindreOg;
    }

    public Integer getAxeOg() {
        return axeOg;
    }

    public void setAxeOg(Integer axeOg) {
        this.axeOg = axeOg;
    }

    public LocalDate getDatePrescription() {
        return datePrescription;
    }

    public void setDatePrescription(LocalDate datePrescription) {
        this.datePrescription = datePrescription;
    }

    public LocalDate getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(LocalDate dateValidite) {
        this.dateValidite = dateValidite;
    }

    public String getPrescripteur() {
        return prescripteur;
    }

    public void setPrescripteur(String prescripteur) {
        this.prescripteur = prescripteur != null ? prescripteur.trim() : null;
    }

    @Override
    public String toString() {
        return "Ordonnance{" +
                "OD(SPH=" + sphereOd + ", CYL=" + cylindreOd + ", AXE=" + axeOd + ")" +
                ", OG(SPH=" + sphereOg + ", CYL=" + cylindreOg + ", AXE=" + axeOg + ")" +
                ", datePrescription=" + datePrescription +
                ", dateValidite=" + dateValidite +
                ", prescripteur='" + prescripteur + '\'' +
                '}';
    }
}
