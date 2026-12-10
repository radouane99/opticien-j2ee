package ma.opticien.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires CP2 vérifiant le modèle JPA (entités Monture, Client, Commande,
 * objet embarqué Ordonnance et horodatage cohérent des étapes de fabrication).
 */
class EntitiesModelTest {

    @Test
    void montureRefusePrixNegatifOuNul() {
        Monture m = new Monture();
        assertThrows(IllegalArgumentException.class, () -> m.setPrix(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> m.setPrix(new BigDecimal("-50.00")));
    }

    @Test
    void clientNeRevelePasMotDePasseDansToString() {
        Client c = new Client("Alaoui", "Salma", "salma@example.com", "HASH_SECRET_123", "0600000000", "Rabat");
        assertEquals("Salma Alaoui", c.getNomComplet());
        assertFalse(c.toString().contains("HASH_SECRET_123"));
    }

    @Test
    void commandeHorodateChaqueEtapeSansEcraserHistorique() {
        Client client = new Client("Bennani", "Youssef", "youssef@example.com", "HASH", "0611111111", "Fès");
        Monture monture = new Monture("RB-5154", "Ray-Ban", "Clubmaster", "Acétate", "Noir",
                new BigDecimal("1490.00"), "clubmaster.svg", true);
        Ordonnance ord = new Ordonnance(
                new BigDecimal("-1.50"), new BigDecimal("-0.50"), 90,
                new BigDecimal("-1.25"), BigDecimal.ZERO, null,
                LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(10), "Dr. Mansouri"
        );

        LocalDateTime t1 = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 12, 2, 14, 30);
        LocalDateTime t3 = LocalDateTime.of(2026, 12, 4, 9, 15);

        Commande cmd = new Commande("CMD-2026-001", client, monture, ord, t1);
        assertEquals(StatutFabrication.COMMANDE_ENREGISTREE, cmd.getStatut());
        assertEquals(t1, cmd.getDateEnregistrement());
        assertNull(cmd.getDateVerresEnFabrication());

        cmd.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, t2);
        cmd.avancerEtape(StatutFabrication.MONTAGE_EN_COURS, t3);

        // Les anciennes dates sont conservées intactes
        assertEquals(t1, cmd.getDateEnregistrement());
        assertEquals(t2, cmd.getDateVerresEnFabrication());
        assertEquals(t3, cmd.getDateMontageEnCours());
        assertEquals(StatutFabrication.MONTAGE_EN_COURS, cmd.getStatut());

        // Impossible de revenir à une étape antérieure
        assertThrows(IllegalStateException.class,
                () -> cmd.avancerEtape(StatutFabrication.VERRES_EN_FABRICATION, LocalDateTime.now()));
    }
}
