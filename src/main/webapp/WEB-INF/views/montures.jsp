<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Catalogue des montures — Opticien Vision+</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur">
    <h1>Catalogue des montures</h1>
    <p class="sous-titre">
        Choisissez votre monture parmi nos modèles disponibles et passez commande avec votre ordonnance.
    </p>

    <%-- F2 : Formulaire de filtrage par prix maximum (utilise param.max en EL) --%>
    <section class="carte" style="margin-bottom: 24px;">
        <form class="formulaire filtre" method="get" action="${pageContext.request.contextPath}/montures">
            <div class="champ">
                <label for="max">Prix maximum (MAD)</label>
                <input type="text"
                       id="max"
                       name="max"
                       inputmode="decimal"
                       placeholder="Ex. 1200"
                       value="<c:out value='${param.max}'/>">
            </div>
            <button type="submit" class="bouton">Filtrer par prix</button>
            <c:if test="${not empty param.max}">
                <a class="bouton secondaire" href="${pageContext.request.contextPath}/montures">Réinitialiser</a>
            </c:if>
        </form>

        <c:if test="${not empty erreurFiltre}">
            <div class="message erreur" style="margin-top: 14px; margin-bottom: 0;">
                <strong>Filtre invalide :</strong> <c:out value="${erreurFiltre}"/>
            </div>
        </c:if>

        <c:if test="${filtreActif}">
            <div class="message info" style="margin-top: 14px; margin-bottom: 0;">
                Filtre actif : montures dont le prix est inférieur ou égal à
                <strong><fmt:formatNumber value="${prixMax}" minFractionDigits="2" maxFractionDigits="2"/> MAD</strong>
                (paramètre <code>max=<c:out value="${param.max}"/></code>) —
                <strong>${nbMontures}</strong> résultat(s).
            </div>
        </c:if>
    </section>

    <p class="aide" style="margin-bottom: 14px;">
        Affichage de <strong>${nbMontures}</strong> monture(s) disponible(s).
    </p>

    <%-- F1 : Affichage des montures avec c:forEach et varStatus --%>
    <c:choose>
        <c:when test="${empty montures}">
            <div class="carte">
                <p style="margin:0">
                    Aucune monture disponible ne correspond à ce budget.
                    <a href="${pageContext.request.contextPath}/montures">Voir tout le catalogue</a>.
                </p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="grille">
                <c:forEach var="m" items="${montures}" varStatus="st">
                    <article class="monture">
                        <div class="visuel">
                            <span class="rang">#${st.count}</span>
                            <img src="${pageContext.request.contextPath}/assets/images/monture.svg" alt="" width="110" height="44" aria-hidden="true">
                        </div>
                        <div class="corps">
                            <span class="marque"><c:out value="${m.marque}"/></span>
                            <div class="modele"><c:out value="${m.modele}"/></div>
                            <div class="reference">Réf. <c:out value="${m.reference}"/> · <c:out value="${m.couleur}"/></div>
                            <p class="aide" style="margin: 6px 0;"><c:out value="${m.description}"/></p>
                            <div class="prix">
                                <fmt:formatNumber value="${m.prix}" minFractionDigits="2" maxFractionDigits="2"/> MAD
                            </div>
                            <a class="bouton"
                               href="${pageContext.request.contextPath}/commande?montureId=${m.id}">
                                Commander cette monture
                            </a>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body>
</html>
