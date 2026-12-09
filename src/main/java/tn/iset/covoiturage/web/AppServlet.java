package tn.iset.covoiturage.web;

import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import tn.iset.covoiturage.grpc.*;

/** Controleur unique : chaque action appelle un service gRPC puis affiche index.jsp. */
@WebServlet(name = "AppServlet", urlPatterns = {"/app"})
public class AppServlet extends HttpServlet {

    private static String s(HttpServletRequest r, String k) {
        String v = r.getParameter(k);
        return v == null ? "" : v.trim();
    }

    private static int i(HttpServletRequest r, String k) {
        try { return Integer.parseInt(s(r, k)); } catch (NumberFormatException e) { return 0; }
    }

    private static double d(HttpServletRequest r, String k) {
        try { return Double.parseDouble(s(r, k)); } catch (NumberFormatException e) { return -1; }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if ("chercher".equals(s(req, "action"))) {
            chercher(req);
        } else {
            req.setAttribute("trajets", listAll());
        }
        chargerMoyennes(req);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = s(req, "action");
        try {
            if ("publier".equals(action)) {
                Trajet t = GrpcClients.trajets().publier(PublierTrajetRequest.newBuilder()
                        .setConducteur(s(req, "conducteur")).setDepart(s(req, "depart"))
                        .setDestination(s(req, "destination")).setDateHeure(s(req, "dateHeure"))
                        .setPlaces(i(req, "places")).setPrix(d(req, "prix")).build());
                req.setAttribute("message", "Trajet publie avec succes (n° " + t.getId() + ")");
            } else if ("reserver".equals(action)) {
                Reservation r = GrpcClients.reservations().reserver(ReserverRequest.newBuilder()
                        .setTrajetId(i(req, "trajetId")).setPassager(s(req, "passager")).build());
                req.setAttribute("message", "Reservation confirmee. Votre numero de reservation : " + r.getId());
            } else if ("noter".equals(action)) {
                Note n = GrpcClients.notations().noter(NoterRequest.newBuilder()
                        .setReservationId(i(req, "reservationId")).setNote(i(req, "note"))
                        .setCommentaire(s(req, "commentaire")).build());
                Moyenne m = GrpcClients.notations().moyenneConducteur(
                        MoyenneRequest.newBuilder().setConducteur(n.getConducteur()).build());
                req.setAttribute("message", "Merci ! " + n.getConducteur() + " a maintenant "
                        + String.format("%.1f", m.getMoyenne()) + "/10 (" + m.getNombre() + " avis)");
            }
        } catch (StatusRuntimeException e) {
            req.setAttribute("erreur", e.getStatus().getCode() + " : " + e.getStatus().getDescription());
        }
        if (req.getAttribute("trajets") == null) req.setAttribute("trajets", listAll());
        chargerMoyennes(req);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    /** Appelle NotationService.ListerMoyennes (streaming) : classement + map conducteur -> moyenne. */
    private void chargerMoyennes(HttpServletRequest req) {
        List<Moyenne> classement = new ArrayList<Moyenne>();
        Map<String, Moyenne> parConducteur = new HashMap<String, Moyenne>();
        try {
            Iterator<Moyenne> it = GrpcClients.notations().listerMoyennes(Vide.newBuilder().build());
            while (it.hasNext()) {
                Moyenne m = it.next();
                classement.add(m);
                parConducteur.put(m.getConducteur(), m);
            }
        } catch (StatusRuntimeException e) {
            req.setAttribute("erreur", e.getStatus().getCode() + " : " + e.getStatus().getDescription());
        }
        req.setAttribute("classement", classement);
        req.setAttribute("moyennes", parConducteur);
    }

    private void chercher(HttpServletRequest req) {
        req.setAttribute("trajets", search(s(req, "depart"), s(req, "destination"), req));
    }

    private List<Trajet> listAll() {
        return search("", "", null);
    }

    private List<Trajet> search(String depart, String dest, HttpServletRequest req) {
        List<Trajet> list = new ArrayList<Trajet>();
        try {
            Iterator<Trajet> it = GrpcClients.trajets().chercher(
                    ChercherTrajetRequest.newBuilder().setDepart(depart).setDestination(dest).build());
            while (it.hasNext()) list.add(it.next());
        } catch (StatusRuntimeException e) {
            if (req != null) req.setAttribute("erreur", e.getStatus().getCode() + " : " + e.getStatus().getDescription());
        }
        return list;
    }
}
