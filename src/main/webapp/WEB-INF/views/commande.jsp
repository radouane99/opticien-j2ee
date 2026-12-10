<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Commander une monture — Opticien Vision+</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur">
    <h1>Passer une commande de lunettes</h1>
    <p class="sous-titre">
        Renseignez les valeurs de votre ordonnance ophtalmologique. La commande ne peut être lancée
        qu'avec une ordonnance valide.
    </p>

    <c:if test="${not empty erreurMonture}">
        <div class="message erreur">
            <c:out value="${erreurMonture}"/>
            <a href="${pageContext.request.contextPath}/montures">Retour au catalogue</a>
        </div>
    </c:if>

    <c:if test="${not empty erreurs}">
        <div class="message erreur">
            <strong>Commande refusée — veuillez corriger les éléments suivants :</strong>
            <ul>
                <c:forEach var="err" items="${erreurs}">
                    <li><c:out value="${err}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <c:if test="${not empty monture and monture.disponible}">
        <div class="carte" style="margin-bottom: 22px;">
            <h2 style="margin-top:0;">Monture sélectionnée</h2>
            <ul class="liste-infos">
                <li><strong>Modèle :</strong> <c:out value="${monture.marque}"/> — <c:out value="${monture.modele}"/></li>
                <li><strong>Référence :</strong> <c:out value="${monture.reference}"/> · <strong>Couleur :</strong> <c:out value="${monture.couleur}"/></li>
                <li><strong>Prix :</strong>
                    <strong><fmt:formatNumber value="${monture.prix}" minFractionDigits="2" maxFractionDigits="2"/> MAD</strong>
                </li>
                <li><strong>Client connecté :</strong> <c:out value="${sessionScope.clientNomComplet}"/> (<c:out value="${sessionScope.clientEmail}"/>)</li>
            </ul>
        </div>

        <div class="carte">
            <h2 style="margin-top:0;">Informations de l'ordonnance</h2>
            <form class="formulaire" method="post" action="${pageContext.request.contextPath}/commande">
                <input type="hidden" name="montureId" value="${monture.id}">

                <div class="deux-colonnes">
                    <div>
                        <h3 style="margin-top:0; color: var(--bleu);">Œil droit (OD)</h3>
                        <div class="champ">
                            <label for="sphereOd">Sphère (SPH) * <span class="aide">(-20.00 à +20.00)</span></label>
                            <input type="text" id="sphereOd" name="sphereOd" required placeholder="-1.50"
                                   value="<c:out value='${param.sphereOd}'/>">
                        </div>
                        <div class="champ">
                            <label for="cylindreOd">Cylindre (CYL) <span class="aide">(-10.00 à +10.00, optionnel)</span></label>
                            <input type="text" id="cylindreOd" name="cylindreOd" placeholder="-0.50"
                                   value="<c:out value='${param.cylindreOd}'/>">
                        </div>
                        <div class="champ">
                            <label for="axeOd">Axe (AXE) <span class="aide">(0° à 180°, requis si CYL ≠ 0)</span></label>
                            <input type="number" id="axeOd" name="axeOd" min="0" max="180" placeholder="90"
                                   value="<c:out value='${param.axeOd}'/>">
                        </div>
                    </div>

                    <div>
                        <h3 style="margin-top:0; color: var(--bleu);">Œil gauche (OG)</h3>
                        <div class="champ">
                            <label for="sphereOg">Sphère (SPH) * <span class="aide">(-20.00 à +20.00)</span></label>
                            <input type="text" id="sphereOg" name="sphereOg" required placeholder="-1.25"
                                   value="<c:out value='${param.sphereOg}'/>">
                        </div>
                        <div class="champ">
                            <label for="cylindreOg">Cylindre (CYL) <span class="aide">(-10.00 à +10.00, optionnel)</span></label>
                            <input type="text" id="cylindreOg" name="cylindreOg" placeholder="-0.25"
                                   value="<c:out value='${param.cylindreOg}'/>">
                        </div>
                        <div class="champ">
                            <label for="axeOg">Axe (AXE) <span class="aide">(0° à 180°, requis si CYL ≠ 0)</span></label>
                            <input type="number" id="axeOg" name="axeOg" min="0" max="180" placeholder="85"
                                   value="<c:out value='${param.axeOg}'/>">
                        </div>
                    </div>
                </div>

                <hr style="border:none; border-top:1px solid var(--bordure); margin: 18px 0;">

                <div class="deux-colonnes">
                    <div class="champ">
                        <label for="datePrescription">Date de prescription *</label>
                        <input type="date" id="datePrescription" name="datePrescription" required
                               value="<c:out value='${not empty param.datePrescription ? param.datePrescription : dateAujourdhui}'/>">
                    </div>
                    <div class="champ">
                        <label for="dateValidite">Date de fin de validité *</label>
                        <input type="date" id="dateValidite" name="dateValidite" required
                               value="<c:out value='${not empty param.dateValidite ? param.dateValidite : dateValiditeDefaut}'/>">
                    </div>
                </div>

                <div class="champ">
                    <label for="prescripteur">Ophtalmologue prescripteur</label>
                    <input type="text" id="prescripteur" name="prescripteur" placeholder="Dr. Karim Mansouri"
                           value="<c:out value='${param.prescripteur}'/>">
                </div>

                <div style="display:flex; gap:12px; flex-wrap:wrap; margin-top:18px;">
                    <button type="submit" class="bouton">Valider et enregistrer la commande</button>
                    <a class="bouton secondaire" href="${pageContext.request.contextPath}/montures">Annuler</a>
                </div>
            </form>
        </div>
    </c:if>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/app.js" defer></script>
</body>
</html>
