<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- CP1 : page d'accueil de vérification du déploiement (aucun scriptlet, uniquement de l'EL). --%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Opticien — Projet 11</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="entete">
    <div class="conteneur">
        <a class="logo" href="${pageContext.request.contextPath}/">
            <span class="icone">👓</span>
            <span>Opticien Vision+<small>Projet 11 — Commandes de lunettes</small></span>
        </a>
    </div>
</header>

<main class="conteneur">
    <section class="heros">
        <h1>Opticien : commandes de lunettes</h1>
        <p>Squelette Maven WAR déployé avec succès sur le serveur d'applications.</p>
    </section>

    <div class="carte">
        <h2 style="margin-top:0">CP1 — Vérification du déploiement</h2>
        <ul class="liste-infos">
            <li><strong>Serveur :</strong> ${pageContext.servletContext.serverInfo}</li>
            <li><strong>Version Servlet :</strong>
                ${pageContext.servletContext.majorVersion}.${pageContext.servletContext.minorVersion}</li>
            <li><strong>Contexte de l'application :</strong> ${pageContext.request.contextPath}</li>
        </ul>
    </div>
</main>

<footer class="pied">Projet 11 — Opticien : commandes de lunettes · Jakarta EE / WildFly</footer>
</body>
</html>
