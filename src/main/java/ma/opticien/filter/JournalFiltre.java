package ma.opticien.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * Filtre de journalisation des accès HTTP (F6 — Journal).
 * <p>
 * Mappé sur {@code /*}, il enregistre dans la console serveur :
 * la date/heure, la méthode HTTP, l'URI demandée, le code de statut HTTP et la durée en ms.
 * Aucun mot de passe ni aucune donnée personnelle sensible (paramètres POST, cookies, etc.)
 * n'est jamais écrit dans les journaux.
 * </p>
 */
@WebFilter(filterName = "JournalFiltre", urlPatterns = "/*")
public class JournalFiltre implements Filter {

    private static final Logger LOGGER = Logger.getLogger(JournalFiltre.class.getName());
    private static final DateTimeFormatter FORMAT_HORODATAGE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long debutNs = System.nanoTime();
        String horodatage = LocalDateTime.now().format(FORMAT_HORODATAGE);
        String methode = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();

        try {
            chain.doFilter(request, response);
        } finally {
            long dureeMs = (System.nanoTime() - debutNs) / 1_000_000L;
            int statut = httpResponse.getStatus();
            LOGGER.info(String.format("[JournalFiltre] %s | %-4s | %s | HTTP %d | %d ms",
                    horodatage, methode, uri, statut, dureeMs));
        }
    }
}
