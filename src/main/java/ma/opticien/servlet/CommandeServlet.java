package ma.opticien.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.opticien.model.Commande;
import ma.opticien.model.Monture;
import ma.opticien.model.Ordonnance;
import ma.opticien.service.CommandeService;
import ma.opticien.service.CommandeValidationException;
import ma.opticien.service.MontureService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur MVC des commandes de lunettes (F3) et du suivi de fabrication (F4).
 * <ul>
 *   <li>{@code GET /commande?montureId=...} : affiche le formulaire de commande et d'ordonnance.</li>
 *   <li>{@code POST /commande} : valide l'ordonnance, persiste la commande dans une transaction
 *       et applique le modèle PRG ({@code sendRedirect("/suivi?id=...")}).</li>
 *   <li>{@code GET /suivi} et {@code GET /suivi?id=...} : affiche le suivi des commandes du client connecté.</li>
 * </ul>
 */
@WebServlet(name = "CommandeServlet", urlPatterns = {"/commande", "/suivi"})
public class CommandeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MontureService montureService = new MontureService();
    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long clientId = getClientIdConnecte(request);
        if (clientId == null) {
            redirigerVersConnexion(request, response);
            return;
        }

        if ("/suivi".equals(request.getServletPath())) {
            afficherSuivi(request, response, clientId);
        } else {
            afficherFormulaireCommande(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // L'identité provient EXCLUSIVEMENT de la session serveur, jamais du formulaire.
        Long clientId = getClientIdConnecte(request);
        if (clientId == null) {
            redirigerVersConnexion(request, response);
            return;
        }

        List<String> erreursParsing = new ArrayList<>();
        Long montureId = parseLong(request.getParameter("montureId"));
        if (montureId == null) {
            erreursParsing.add("Monture sélectionnée invalide.");
        }

        BigDecimal sphereOd = parseDecimal(request.getParameter("sphereOd"), "Sphère œil droit (OD)", true, erreursParsing);
        BigDecimal cylindreOd = parseDecimal(request.getParameter("cylindreOd"), "Cylindre œil droit (OD)", false, erreursParsing);
        Integer axeOd = parseInteger(request.getParameter("axeOd"), "Axe œil droit (OD)", erreursParsing);

        BigDecimal sphereOg = parseDecimal(request.getParameter("sphereOg"), "Sphère œil gauche (OG)", true, erreursParsing);
        BigDecimal cylindreOg = parseDecimal(request.getParameter("cylindreOg"), "Cylindre œil gauche (OG)", false, erreursParsing);
        Integer axeOg = parseInteger(request.getParameter("axeOg"), "Axe œil gauche (OG)", erreursParsing);

        LocalDate datePrescription = parseDate(request.getParameter("datePrescription"), "Date de prescription", erreursParsing);
        LocalDate dateValidite = parseDate(request.getParameter("dateValidite"), "Date de validité", erreursParsing);
        String prescripteur = request.getParameter("prescripteur");

        if (!erreursParsing.isEmpty()) {
            reafficherFormulaireAvecErreurs(request, response, montureId, erreursParsing);
            return;
        }

        Ordonnance ordonnance = new Ordonnance(
                sphereOd, cylindreOd, axeOd,
                sphereOg, cylindreOg, axeOg,
                datePrescription, dateValidite, prescripteur);

        try {
            Commande commande = commandeService.creerCommande(clientId, montureId, ordonnance);
            // Modèle PRG (Post / Redirect / Get) pour éviter la double soumission
            response.sendRedirect(request.getContextPath() + "/suivi?id=" + commande.getId() + "&created=1");
        } catch (CommandeValidationException e) {
            reafficherFormulaireAvecErreurs(request, response, montureId, e.getErreurs());
        }
    }

    private void afficherFormulaireCommande(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long montureId = parseLong(request.getParameter("montureId"));
        Monture monture = montureId != null ? montureService.trouverParId(montureId) : null;

        if (monture == null) {
            request.setAttribute("erreurMonture",
                    "Veuillez choisir une monture valide dans le catalogue avant de commander.");
        } else if (!monture.isDisponible()) {
            request.setAttribute("erreurMonture",
                    "Cette monture est actuellement indisponible à la commande.");
        }

        request.setAttribute("monture", monture);
        request.setAttribute("dateAujourdhui", LocalDate.now().toString());
        request.setAttribute("dateValiditeDefaut", LocalDate.now().plusMonths(12).toString());
        request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
    }

    private void reafficherFormulaireAvecErreurs(HttpServletRequest request, HttpServletResponse response,
                                                 Long montureId, List<String> erreurs)
            throws ServletException, IOException {

        Monture monture = montureId != null ? montureService.trouverParId(montureId) : null;
        request.setAttribute("monture", monture);
        request.setAttribute("erreurs", erreurs);
        request.setAttribute("dateAujourdhui", LocalDate.now().toString());
        request.setAttribute("dateValiditeDefaut", LocalDate.now().plusMonths(12).toString());
        request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
    }

    private void afficherSuivi(HttpServletRequest request, HttpServletResponse response, Long clientId)
            throws ServletException, IOException {

        List<Commande> commandesClient = commandeService.listerParClient(clientId);
        request.setAttribute("commandesClient", commandesClient);

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            Long commandeId = parseLong(idParam);
            if (commandeId == null) {
                request.setAttribute("erreurAcces", "Identifiant de commande invalide.");
            } else {
                Commande commande = commandeService.trouverParId(commandeId);
                if (commande == null) {
                    request.setAttribute("erreurAcces", "Aucune commande ne correspond à l'identifiant demandé.");
                } else if (!commande.getClient().getId().equals(clientId)) {
                    // Protection contre la consultation d'une commande appartenant à un autre client
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    request.setAttribute("erreurAcces",
                            "Accès refusé : vous ne pouvez consulter que vos propres commandes.");
                } else {
                    request.setAttribute("commande", commande);
                }
            }
        } else if (!commandesClient.isEmpty()) {
            request.setAttribute("commande", commandesClient.get(0));
        }

        request.getRequestDispatcher("/WEB-INF/views/suivi.jsp").forward(request, response);
    }

    private Long getClientIdConnecte(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(AuthServlet.SESSION_CLIENT_ID);
        return (attr instanceof Long id) ? id : null;
    }

    private void redirigerVersConnexion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(true);
        String cible = request.getServletPath();
        if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
            cible += "?" + request.getQueryString();
        }
        session.setAttribute(AuthServlet.SESSION_REDIRECT_AFTER_LOGIN, cible);
        response.sendRedirect(request.getContextPath() + "/connexion");
    }

    private Long parseLong(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseDecimal(String val, String libelle, boolean obligatoire, List<String> erreurs) {
        if (val == null || val.isBlank()) {
            if (obligatoire) {
                erreurs.add(libelle + " : valeur obligatoire.");
            }
            return null;
        }
        try {
            return new BigDecimal(val.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            erreurs.add(libelle + " : format numérique invalide (ex. -1.50).");
            return null;
        }
    }

    private Integer parseInteger(String val, String libelle, List<String> erreurs) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(val.trim());
        } catch (NumberFormatException e) {
            erreurs.add(libelle + " : entier attendu entre 0 et 180.");
            return null;
        }
    }

    private LocalDate parseDate(String val, String libelle, List<String> erreurs) {
        if (val == null || val.isBlank()) {
            erreurs.add(libelle + " : date obligatoire.");
            return null;
        }
        try {
            return LocalDate.parse(val.trim());
        } catch (DateTimeParseException e) {
            erreurs.add(libelle + " : format de date invalide (AAAA-MM-JJ attendu).");
            return null;
        }
    }
}
