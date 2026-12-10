package ma.opticien.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.opticien.dao.ClientDAO;
import ma.opticien.model.Client;
import ma.opticien.util.PasswordUtil;

import java.io.IOException;
import java.util.Optional;

/**
 * Contrôleur d'authentification client (F5) :
 * <ul>
 *   <li>{@code GET /connexion} : affiche le formulaire de connexion.</li>
 *   <li>{@code POST /connexion} : vérifie l'e-mail via {@code ClientDAO.findByEmail()}
 *       ({@code getSingleResult()} + gestion {@code NoResultException}) et le mot de passe haché,
 *       crée une {@link HttpSession} et redirige via {@code sendRedirect()}.</li>
 *   <li>{@code GET /deconnexion} : invalide la session et redirige vers le catalogue.</li>
 * </ul>
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/connexion", "/deconnexion"})
public class AuthServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_CLIENT_ID = "clientId";
    public static final String SESSION_CLIENT_NOM = "clientNomComplet";
    public static final String SESSION_CLIENT_EMAIL = "clientEmail";
    public static final String SESSION_REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    private final ClientDAO clientDAO = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if ("/deconnexion".equals(request.getServletPath())) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/montures");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");

        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            request.setAttribute("erreur", "Veuillez renseigner votre adresse e-mail et votre mot de passe.");
            request.setAttribute("emailSaisi", email != null ? email.trim() : "");
            request.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(request, response);
            return;
        }

        Optional<Client> clientOpt = clientDAO.findByEmail(email);
        if (clientOpt.isEmpty() || !PasswordUtil.verify(motDePasse, clientOpt.get().getMotDePasse())) {
            request.setAttribute("erreur", "Identifiants incorrects. Veuillez vérifier votre e-mail et votre mot de passe.");
            request.setAttribute("emailSaisi", email.trim());
            request.getRequestDispatcher("/WEB-INF/views/connexion.jsp").forward(request, response);
            return;
        }

        Client client = clientOpt.get();

        // Préserver une éventuelle cible de redirection avant renouvellement de session
        HttpSession ancienneSession = request.getSession(false);
        String cible = null;
        if (ancienneSession != null) {
            Object saved = ancienneSession.getAttribute(SESSION_REDIRECT_AFTER_LOGIN);
            if (saved instanceof String s && s.startsWith("/") && !s.startsWith("//")) {
                cible = s;
            }
            ancienneSession.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_CLIENT_ID, client.getId());
        session.setAttribute(SESSION_CLIENT_NOM, client.getNomComplet());
        session.setAttribute(SESSION_CLIENT_EMAIL, client.getEmail());

        if (cible != null) {
            response.sendRedirect(request.getContextPath() + cible);
        } else {
            response.sendRedirect(request.getContextPath() + "/montures");
        }
    }
}
