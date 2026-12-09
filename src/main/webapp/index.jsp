<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.util.Map, tn.iset.covoiturage.grpc.Trajet, tn.iset.covoiturage.grpc.Moyenne"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Covoiturage</title>
<style>
 body{font-family:Arial,sans-serif;max-width:900px;margin:20px auto;padding:0 12px;background:#f4f6f8;color:#222}
 h1{color:#0b6b4d} fieldset{background:#fff;border:1px solid #cfd8dc;border-radius:8px;margin-bottom:16px}
 legend{font-weight:bold;color:#0b6b4d} label{display:inline-block;width:120px;margin:4px 0}
 input{padding:4px;margin:2px} button{background:#0b6b4d;color:#fff;border:0;padding:6px 14px;border-radius:4px;cursor:pointer}
 table{width:100%;border-collapse:collapse;background:#fff} th,td{border:1px solid #cfd8dc;padding:6px;text-align:left}
 th{background:#e0f2ee} .ok{background:#d4edda;padding:8px;border-radius:4px} .ko{background:#f8d7da;padding:8px;border-radius:4px}
</style>
</head>
<body>
<h1>Covoiturage</h1>
<% if (request.getAttribute("message") != null) { %><p class="ok"><%= request.getAttribute("message") %></p><% } %>
<% if (request.getAttribute("erreur") != null) { %><p class="ko">Erreur : <%= request.getAttribute("erreur") %></p><% } %>

<fieldset><legend>Chercher un trajet</legend>
<form method="get" action="app">
 <input type="hidden" name="action" value="chercher">
 <label>Depart</label><input name="depart">
 <label style="width:90px">Destination</label><input name="destination">
 <button>Chercher</button>
</form></fieldset>

<fieldset><legend>Trajets disponibles</legend>
<table>
<tr><th>N°</th><th>Conducteur</th><th>Trajet</th><th>Date</th><th>Places</th><th>Prix (DT)</th><th>Note conducteur</th></tr>
<%
 Map<String, Moyenne> moyennes = (Map<String, Moyenne>) request.getAttribute("moyennes");
 List<Trajet> trajets = (List<Trajet>) request.getAttribute("trajets");
 if (trajets == null || trajets.isEmpty()) {
%><tr><td colspan="7">Aucun trajet.</td></tr><%
 } else { for (Trajet t : trajets) {
%><tr><td><%= t.getId() %></td><td><%= t.getConducteur() %></td>
<td><%= t.getDepart() %> &rarr; <%= t.getDestination() %></td><td><%= t.getDateHeure() %></td>
<td><%= t.getPlacesDispo() %>/<%= t.getPlacesTotal() %></td><td><%= t.getPrix() %></td>
<td><% Moyenne mo = (moyennes == null) ? null : moyennes.get(t.getConducteur());
 if (mo == null) { %>Pas encore note<% } else { %><%= String.format("%.1f", mo.getMoyenne()) %>/10 (<%= mo.getNombre() %> avis)<% } %></td></tr>
<% } } %>
</table></fieldset>

<fieldset><legend>Classement des conducteurs</legend>
<table>
<tr><th>Conducteur</th><th>Nombre de notes</th><th>Moyenne /10</th></tr>
<%
 List<Moyenne> classement = (List<Moyenne>) request.getAttribute("classement");
 if (classement == null || classement.isEmpty()) {
%><tr><td colspan="3">Aucune note pour le moment.</td></tr><%
 } else { for (Moyenne m : classement) {
%><tr><td><%= m.getConducteur() %></td><td><%= m.getNombre() %></td><td><b><%= String.format("%.1f", m.getMoyenne()) %></b> / 10</td></tr>
<% } } %>
</table></fieldset>

<fieldset><legend>Publier un trajet</legend>
<form method="post" action="app">
 <input type="hidden" name="action" value="publier">
 <label>Conducteur</label><input name="conducteur" required><br>
 <label>Depart</label><input name="depart" required><br>
 <label>Destination</label><input name="destination" required><br>
 <label>Date / heure</label><input name="dateHeure" placeholder="2026-12-01 08:00" required><br>
 <label>Places</label><input name="places" type="number" min="1" required><br>
 <label>Prix (DT)</label><input name="prix" type="number" step="0.5" min="0" required><br>
 <button>Publier</button>
</form></fieldset>

<fieldset><legend>Reserver une place</legend>
<form method="post" action="app">
 <input type="hidden" name="action" value="reserver">
 <label>N° du trajet</label><input name="trajetId" type="number" required><br>
 <label>Votre nom</label><input name="passager" required><br>
 <button>Reserver</button>
</form></fieldset>

<fieldset><legend>Noter le conducteur</legend>
<form method="post" action="app">
 <input type="hidden" name="action" value="noter">
 <label>N° reservation</label><input name="reservationId" type="number" required><br>
 <label>Note (1-10)</label><input name="note" type="number" min="1" max="10" required><br>
 <label>Commentaire</label><input name="commentaire"><br>
 <button>Envoyer</button>
</form></fieldset>
</body>
</html>
