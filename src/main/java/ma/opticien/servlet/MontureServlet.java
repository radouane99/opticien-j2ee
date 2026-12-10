package ma.opticien.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.opticien.model.Monture;
import ma.opticien.service.MontureService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur MVC du catalogue des montures (F1) et du filtrage par prix maximum (F2).
 * <ul>
 *   <li>{@code GET /montures} : affiche toutes les montures disponibles (JPQL).</li>
 *   <li>{@code GET /montures?max=1200} : filtre les montures dont le prix &lt;= max (JPQL paramétrée).</li>
 * </ul>
 * Aucune donnée d'état utilisateur n'est stockée dans des attributs d'instance (thread-safe).
 */
@WebServlet(name = "MontureServlet", urlPatterns = "/montures")
public class MontureServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final MontureService montureService = new MontureService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String maxParam = request.getParameter("max");
        List<Monture> montures;

        if (maxParam != null && !maxParam.isBlank()) {
            try {
                BigDecimal prixMax = montureService.validerPrixMax(maxParam);
                montures = montureService.filtrerParPrixMax(prixMax);
                request.setAttribute("filtreActif", true);
                request.setAttribute("prixMax", prixMax);
            } catch (IllegalArgumentException e) {
                request.setAttribute("erreurFiltre", e.getMessage());
                request.setAttribute("filtreActif", false);
                montures = montureService.listerDisponibles();
            }
        } else {
            request.setAttribute("filtreActif", false);
            montures = montureService.listerDisponibles();
        }

        request.setAttribute("montures", montures);
        request.setAttribute("nbMontures", montures.size());
        request.getRequestDispatcher("/WEB-INF/views/montures.jsp").forward(request, response);
    }
}
