/*
 * Interactions simples côté client — Projet 11 Opticien.
 * Remarque : toute règle métier (ordonnance, prix, authentification) est
 * impérativement vérifiée côté serveur ; ce script améliore uniquement le confort de saisie.
 */
document.addEventListener("DOMContentLoaded", function () {
    var datePresc = document.getElementById("datePrescription");
    var dateValid = document.getElementById("dateValidite");

    if (datePresc && dateValid) {
        datePresc.addEventListener("change", function () {
            if (!datePresc.value) {
                return;
            }
            var d = new Date(datePresc.value + "T00:00:00");
            if (isNaN(d.getTime())) {
                return;
            }
            d.setFullYear(d.getFullYear() + 1);
            var yyyy = d.getFullYear();
            var mm = String(d.getMonth() + 1).padStart(2, "0");
            var dd = String(d.getDate()).padStart(2, "0");
            dateValid.value = yyyy + "-" + mm + "-" + dd;
        });
    }
});
