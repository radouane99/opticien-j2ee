<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Suivi de fabrication — Opticien Vision+</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<main class="conteneur">
    <h1>Suivi de fabrication</h1>
    <p class="sous-titre">
        Consultez l'état d'avancement et l'horodatage de chacune de vos commandes.
    </p>

    <c:if test="${param.created == '1'}">
        <div class="message succes">
            <strong>Commande enregistrée avec succès !</strong>
            Votre ordonnance a été validée et votre commande a bien été transmise à l'atelier.
        </div>
    </c:if>

    <c:if test="${not empty erreurAcces}">
        <div class="message erreur">
            <strong>Accès non autorisé :</strong> <c:out value="${erreurAcces}"/>
        </div>
    </c:if>

    <c:if test="${not empty commande}">
        <div class="carte" style="margin-bottom: 24px;">
            <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
                <h2 style="margin:0;">Commande <c:out value="${commande.reference}"/></h2>
                <span class="badge ${commande.statut == 'COMMANDE_PRETE' ? 'ok' : ''}">
                    <c:out value="${commande.statut.libelle}"/>
                </span>
            </div>

            <%-- F4 : Message contextuel adapté selon le statut grâce à c:choose --%>
            <div class="message ${commande.statut == 'COMMANDE_PRETE' ? 'succes' : 'info'}" style="margin-top: 16px;">
                <c:choose>
                    <c:when test="${commande.statut == 'COMMANDE_ENREGISTREE'}">
                        Votre commande est enregistrée avec une ordonnance valide. Elle attend sa prise en charge par le laboratoire verrier.
                    </c:when>
                    <c:when test="${commande.statut == 'VERRES_EN_FABRICATION'}">
                        Vos verres correcteurs sont actuellement en cours de taillage et de traitement sur mesure.
                    </c:when>
                    <c:when test="${commande.statut == 'MONTAGE_EN_COURS'}">
                        Nos opticiens procèdent au montage et à l'ajustement des verres sur votre monture.
                    </c:when>
                    <c:when test="${commande.statut == 'CONTROLE_QUALITE'}">
                        Vos lunettes passent les vérifications optiques finales (centrage, puissance et finitions).
                    </c:when>
                    <c:when test="${commande.statut == 'COMMANDE_PRETE'}">
                        Bonne nouvelle ! Vos lunettes sont prêtes et disponibles au retrait en magasin.
                    </c:when>
                    <c:otherwise>
                        Statut de fabrication en cours de mise à jour.
                    </c:otherwise>
                </c:choose>
            </div>

            <%-- Frise visuelle chronologique des 5 étapes horodatées --%>
            <div class="etapes" aria-label="Étapes de fabrication">
                <div class="etape ${commande.statut.ordre == 1 ? 'courante' : 'terminee'}">
                    <span class="num">1</span>
                    <span class="titre">Enregistrée</span>
                    <span class="horodatage"><c:out value="${commande.dateEnregistrementFormatee}"/></span>
                </div>
                <div class="etape ${commande.statut.ordre == 2 ? 'courante' : (commande.statut.ordre > 2 ? 'terminee' : '')}">
                    <span class="num">2</span>
                    <span class="titre">Fabrication verres</span>
                    <span class="horodatage"><c:out value="${commande.dateVerresEnFabricationFormatee}"/></span>
                </div>
                <div class="etape ${commande.statut.ordre == 3 ? 'courante' : (commande.statut.ordre > 3 ? 'terminee' : '')}">
                    <span class="num">3</span>
                    <span class="titre">Montage</span>
                    <span class="horodatage"><c:out value="${commande.dateMontageEnCoursFormatee}"/></span>
                </div>
                <div class="etape ${commande.statut.ordre == 4 ? 'courante' : (commande.statut.ordre > 4 ? 'terminee' : '')}">
                    <span class="num">4</span>
                    <span class="titre">Contrôle qualité</span>
                    <span class="horodatage"><c:out value="${commande.dateControleQualiteFormatee}"/></span>
                </div>
                <div class="etape ${commande.statut.ordre == 5 ? 'terminee' : ''}">
                    <span class="num">5</span>
                    <span class="titre">Prête</span>
                    <span class="horodatage"><c:out value="${commande.dateCommandePreteFormatee}"/></span>
                </div>
            </div>

            <div class="deux-colonnes" style="margin-top: 16px;">
                <div>
                    <h3 style="margin-top:0;">Monture &amp; commande</h3>
                    <ul class="liste-infos">
                        <li><strong>Référence commande :</strong> <c:out value="${commande.reference}"/></li>
                        <li><strong>Date de commande :</strong> <c:out value="${commande.dateCommandeFormatee}"/></li>
                        <li><strong>Monture :</strong> <c:out value="${commande.monture.marque}"/> — <c:out value="${commande.monture.modele}"/> (<c:out value="${commande.monture.reference}"/>)</li>
                        <li><strong>Prix :</strong> <fmt:formatNumber value="${commande.monture.prix}" minFractionDigits="2" maxFractionDigits="2"/> MAD</li>
                    </ul>
                </div>
                <div>
                    <h3 style="margin-top:0;">Ordonnance enregistrée</h3>
                    <ul class="liste-infos">
                        <li><strong>Œil droit (OD) :</strong>
                            SPH <c:out value="${commande.ordonnance.sphereOd}"/>
                            <c:if test="${not empty commande.ordonnance.cylindreOd}"> · CYL <c:out value="${commande.ordonnance.cylindreOd}"/></c:if>
                            <c:if test="${not empty commande.ordonnance.axeOd}"> · AXE <c:out value="${commande.ordonnance.axeOd}"/>°</c:if>
                        </li>
                        <li><strong>Œil gauche (OG) :</strong>
                            SPH <c:out value="${commande.ordonnance.sphereOg}"/>
                            <c:if test="${not empty commande.ordonnance.cylindreOg}"> · CYL <c:out value="${commande.ordonnance.cylindreOg}"/></c:if>
                            <c:if test="${not empty commande.ordonnance.axeOg}"> · AXE <c:out value="${commande.ordonnance.axeOg}"/>°</c:if>
                        </li>
                        <li><strong>Prescription :</strong> <c:out value="${commande.ordonnance.datePrescription}"/>
                            · <strong>Valide jusqu'au :</strong> <c:out value="${commande.ordonnance.dateValidite}"/></li>
                        <c:if test="${not empty commande.ordonnance.prescripteur}">
                            <li><strong>Prescripteur :</strong> <c:out value="${commande.ordonnance.prescripteur}"/></li>
                        </c:if>
                    </ul>
                </div>
            </div>

            <h3>Détail chronologique des étapes</h3>
            <table class="tableau">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Étape de fabrication</th>
                        <th>État</th>
                        <th>Date et heure</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>1</td>
                        <td>Commande enregistrée</td>
                        <td><span class="badge ok">Effectuée</span></td>
                        <td><c:out value="${commande.dateEnregistrementFormatee}"/></td>
                    </tr>
                    <tr>
                        <td>2</td>
                        <td>Verres en fabrication</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty commande.dateVerresEnFabrication}"><span class="badge ok">Effectuée</span></c:when>
                                <c:otherwise><span class="aide">En attente</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${commande.dateVerresEnFabricationFormatee}"/></td>
                    </tr>
                    <tr>
                        <td>3</td>
                        <td>Montage en cours</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty commande.dateMontageEnCours}"><span class="badge ok">Effectuée</span></c:when>
                                <c:otherwise><span class="aide">En attente</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${commande.dateMontageEnCoursFormatee}"/></td>
                    </tr>
                    <tr>
                        <td>4</td>
                        <td>Contrôle qualité</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty commande.dateControleQualite}"><span class="badge ok">Effectuée</span></c:when>
                                <c:otherwise><span class="aide">En attente</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${commande.dateControleQualiteFormatee}"/></td>
                    </tr>
                    <tr>
                        <td>5</td>
                        <td>Commande prête</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty commande.dateCommandePrete}"><span class="badge ok">Effectuée</span></c:when>
                                <c:otherwise><span class="aide">En attente</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${commande.dateCommandePreteFormatee}"/></td>
                    </tr>
                </tbody>
            </table>
        </div>
    </c:if>

    <section class="carte">
        <h2 style="margin-top:0;">Mes commandes</h2>
        <c:choose>
            <c:when test="${empty commandesClient}">
                <p class="aide">Vous n'avez encore passé aucune commande.
                    <a href="${pageContext.request.contextPath}/montures">Découvrir le catalogue</a>.
                </p>
            </c:when>
            <c:otherwise>
                <table class="tableau">
                    <thead>
                        <tr>
                            <th>Référence</th>
                            <th>Monture</th>
                            <th>Date</th>
                            <th>Statut</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cmd" items="${commandesClient}">
                            <tr>
                                <td><strong><c:out value="${cmd.reference}"/></strong></td>
                                <td><c:out value="${cmd.monture.marque}"/> <c:out value="${cmd.monture.modele}"/></td>
                                <td><c:out value="${cmd.dateCommandeFormatee}"/></td>
                                <td><span class="badge ${cmd.statut == 'COMMANDE_PRETE' ? 'ok' : ''}"><c:out value="${cmd.statut.libelle}"/></span></td>
                                <td><a href="${pageContext.request.contextPath}/suivi?id=${cmd.id}">Voir le suivi</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
</body>
</html>
