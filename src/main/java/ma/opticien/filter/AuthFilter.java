package ma.opticien.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.opticien.servlet.AuthServlet;

import java.io.IOException;

/**
 * Filtre d'authentification côté serveur (F6 — Garde).
 * <p>
 * Protège l'accès à {@code /commande} (création d'une commande) ainsi qu'à {@code /suivi}
 * (suivi personnel de fabrication) : si aucun client n'est présent en session, l'utilisateur
 * est immédiatement redirigé vers {@code /connexion} via {@code sendRedirect()}.
 * </p>
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/commande", "/suivi"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        boolean estConnecte = session != null
                && session.getAttribute(AuthServlet.SESSION_CLIENT_ID) instanceof Long;

        if (!estConnecte) {
            // Mémoriser l'URL demandée (pour un GET) afin d'y revenir après connexion
            if ("GET".equalsIgnoreCase(httpRequest.getMethod())) {
                HttpSession nouvelleSession = httpRequest.getSession(true);
                String cible = httpRequest.getServletPath();
                String query = httpRequest.getQueryString();
                if (query != null && !query.isBlank()) {
                    cible += "?" + query;
                }
                nouvelleSession.setAttribute(AuthServlet.SESSION_REDIRECT_AFTER_LOGIN, cible);
            }
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/connexion");
            return;
        }

        // Client authentifié : poursuivre la chaîne des filtres et vers la Servlet cible
        chain.doFilter(request, response);
    }
}
