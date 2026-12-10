<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  F7 : Page d'erreur centralisée (HTTP 404 et java.lang.Exception).
  N'affiche JAMAIS de stack trace, de chemin local ni d'information technique sensible.
--%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Erreur — Opticien Vision+</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur" style="max-width: 640px;">
    <div class="carte" style="text-align: center; padding: 36px 28px;">
        <c:set var="codeErreur" value="${requestScope['jakarta.servlet.error.status_code']}"/>

        <c:choose>
            <c:when test="${codeErreur == 404}">
                <div style="font-size: 3rem; font-weight: 700; color: var(--bleu);">404</div>
                <h1>Page introuvable</h1>
                <p class="sous-titre">
                    La ressource demandée n'existe pas ou a été déplacée.
                </p>
            </c:when>
            <c:when test="${codeErreur == 403}">
                <div style="font-size: 3rem; font-weight: 700; color: var(--erreur);">403</div>
                <h1>Accès refusé</h1>
                <p class="sous-titre">
                    Vous n'êtes pas autorisé à accéder à cette ressource.
                </p>
            </c:when>
            <c:otherwise>
                <div style="font-size: 3rem; font-weight: 700; color: var(--erreur);">
                    <c:out value="${not empty codeErreur ? codeErreur : 'Erreur'}"/>
                </div>
                <h1>Une erreur inattendue est survenue</h1>
                <p class="sous-titre">
                    Votre demande n'a pas pu être traitée pour le moment. Veuillez réessayer ou revenir à l'accueil.
                </p>
            </c:otherwise>
        </c:choose>

        <div style="display:flex; justify-content:center; gap:12px; flex-wrap:wrap; margin-top: 22px;">
            <a class="bouton" href="${pageContext.request.contextPath}/montures">Voir le catalogue</a>
            <a class="bouton secondaire" href="${pageContext.request.contextPath}/">Retour à l'accueil</a>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body>
</html>
