package ma.opticien.service;

import ma.opticien.model.Ordonnance;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires CP5 : règles métier de validation d'une ordonnance ophtalmologique.
 */
class OrdonnanceValidationServiceTest {

    private final OrdonnanceValidationService validator = new OrdonnanceValidationService(12);
    private final LocalDate refDate = LocalDate.of(2026, 12, 10);

    @Test
    void accepteOrdonnanceValideComplete() {
        Ordonnance ord = new Ordonnance(
                new BigDecimal("-1.75"), new BigDecimal("-0.50"), 90,
                new BigDecimal("-1.50"), new BigDecimal("0.00"), null,
                refDate.minusMonths(2), refDate.plusMonths(10), "Dr. Mansouri"
        );
        assertTrue(validator.valider(ord, refDate).isEmpty());
    }

    @Test
    void refuseOrdonnanceExpireeOuTropAncienne() {
        Ordonnance expiree = new Ordonnance(
                new BigDecimal("-1.00"), null, null,
                new BigDecimal("-1.00"), null, null,
                refDate.minusMonths(6), refDate.minusDays(1), "Dr. Mansouri"
        );
        List<String> erreurs = validator.valider(expiree, refDate);
        assertFalse(erreurs.isEmpty());
        assertTrue(erreurs.stream().anyMatch(m -> m.contains("expirée")));

        Ordonnance tropAncienne = new Ordonnance(
                new BigDecimal("-1.00"), null, null,
                new BigDecimal("-1.00"), null, null,
                refDate.minusMonths(14), refDate.plusMonths(2), "Dr. Mansouri"
        );
        List<String> erreursAncienne = validator.valider(tropAncienne, refDate);
        assertTrue(erreursAncienne.stream().anyMatch(m -> m.contains("12 mois")));
    }

    @Test
    void refuseCorrectionsIncoherentesOuHorsBornes() {
        Ordonnance invalide = new Ordonnance(
                new BigDecimal("-25.00"), new BigDecimal("-1.00"), null, // sphère hors borne + CYL sans AXE
                new BigDecimal("1.50"), new BigDecimal("-0.50"), 210,    // AXE > 180
                refDate.plusDays(3), refDate.minusDays(2), "Dr. Test"    // date future + validité < prescription
        );
        List<String> erreurs = validator.valider(invalide, refDate);
        assertTrue(erreurs.size() >= 5, "Doit détecter toutes les incohérences : " + erreurs);
    }
}
