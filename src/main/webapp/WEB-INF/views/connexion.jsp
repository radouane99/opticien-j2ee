<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion client — Opticien Vision+</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur" style="max-width: 520px;">
    <h1>Connexion espace client</h1>
    <p class="sous-titre">
        Authentifiez-vous pour commander une monture avec votre ordonnance et suivre vos commandes.
    </p>

    <c:if test="${not empty erreur}">
        <div class="message erreur">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <div class="carte">
        <form class="formulaire" method="post" action="${pageContext.request.contextPath}/connexion">
            <div class="champ">
                <label for="email">Adresse e-mail</label>
                <input type="email"
                       id="email"
                       name="email"
                       required
                       autocomplete="email"
                       placeholder="client@opticien.ma"
                       value="<c:out value='${emailSaisi}'/>">
            </div>

            <div class="champ">
                <label for="motDePasse">Mot de passe</label>
                <input type="password"
                       id="motDePasse"
                       name="motDePasse"
                       required
                       autocomplete="current-password"
                       placeholder="Votre mot de passe">
            </div>

            <button type="submit" class="bouton" style="width:100%;">Se connecter</button>
        </form>
    </div>

    <div class="message info" style="margin-top: 20px;">
        <strong>Compte de démonstration :</strong><br>
        E-mail : <code>client@opticien.ma</code> · Mot de passe : <code>Opticien2026!</code>
    </div>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body>
</html>
