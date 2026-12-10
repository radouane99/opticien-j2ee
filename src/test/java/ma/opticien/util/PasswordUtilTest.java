package ma.opticien.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du hachage PBKDF2 des mots de passe clients.
 */
class PasswordUtilTest {

    @Test
    void hashEtVerificationFonctionnentAvecSelAleatoire() {
        String h1 = PasswordUtil.hash("Opticien2026!");
        String h2 = PasswordUtil.hash("Opticien2026!");

        assertNotEquals("Opticien2026!", h1);
        assertNotEquals(h1, h2, "Chaque hachage doit utiliser un sel différent");
        assertTrue(PasswordUtil.verify("Opticien2026!", h1));
        assertTrue(PasswordUtil.verify("Opticien2026!", h2));
        assertFalse(PasswordUtil.verify("MauvaisMotDePasse", h1));
        assertFalse(PasswordUtil.verify(null, h1));
        assertFalse(PasswordUtil.verify("Opticien2026!", "format-invalide"));
    }
}
