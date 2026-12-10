<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Opticien Vision+ — Commandes de lunettes</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur">
    <section class="heros">
        <h1>Vos lunettes sur mesure, du choix de la monture au suivi d'atelier</h1>
        <p>
            Explorez notre catalogue de montures, saisissez votre ordonnance ophtalmologique vérifiée
            et suivez chaque étape horodatée de fabrication de vos verres.
        </p>
        <div style="display:flex; gap:12px; flex-wrap:wrap; margin-top:20px;">
            <a class="bouton or" href="${pageContext.request.contextPath}/montures">Parcourir le catalogue</a>
            <c:choose>
                <c:when test="${not empty sessionScope.clientId}">
                    <a class="bouton secondaire" href="${pageContext.request.contextPath}/suivi">Suivre mes commandes</a>
                </c:when>
                <c:otherwise>
                    <a class="bouton secondaire" href="${pageContext.request.contextPath}/connexion">Espace client</a>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <div class="grille">
        <div class="carte">
            <h2 style="margin-top:0">1. Catalogue &amp; budget</h2>
            <p class="aide">Consultez nos montures disponibles et filtrez instantanément par prix maximum.</p>
            <a href="${pageContext.request.contextPath}/montures">Voir les montures →</a>
        </div>
        <div class="carte">
            <h2 style="margin-top:0">2. Ordonnance contrôlée</h2>
            <p class="aide">Chaque commande vérifie la validité des corrections OD/OG et les dates de prescription.</p>
            <a href="${pageContext.request.contextPath}/connexion">Se connecter pour commander →</a>
        </div>
        <div class="carte">
            <h2 style="margin-top:0">3. Suivi horodaté</h2>
            <p class="aide">Suivez les 5 étapes de fabrication en temps réel dans votre espace client sécurisé.</p>
            <a href="${pageContext.request.contextPath}/suivi">Consulter le suivi →</a>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body>
</html>
