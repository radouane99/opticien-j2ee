package ma.opticien.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires CP4 : validation du paramètre de filtrage par prix maximum (F2).
 */
class MontureServiceTest {

    private final MontureService service = new MontureService(null);

    @Test
    void acceptePrixEntierOuDecimalAvecPointOuVirgule() {
        assertEquals(new BigDecimal("1200"), service.validerPrixMax("1200"));
        assertEquals(new BigDecimal("990.50"), service.validerPrixMax(" 990.50 "));
        assertEquals(new BigDecimal("1490.5"), service.validerPrixMax("1490,5"));
        assertNull(service.validerPrixMax("   "));
    }

    @Test
    void refuseValeursNegativesNullesOuNonNumeriques() {
        assertThrows(IllegalArgumentException.class, () -> service.validerPrixMax("0"));
        assertThrows(IllegalArgumentException.class, () -> service.validerPrixMax("-250"));
        assertThrows(IllegalArgumentException.class, () -> service.validerPrixMax("abc"));
        assertThrows(IllegalArgumentException.class, () -> service.validerPrixMax("1200 MAD"));
    }
}
