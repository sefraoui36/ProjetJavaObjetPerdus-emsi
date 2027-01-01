package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.model.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class MatchingService {
    public record Resultat(ObjetTrouve objet, int score) {}

    /** Catégorie 40, couleur 20, marque 20, lieu 10, date 10. */
    public int score(ObjetPerdu p, ObjetTrouve t) {
        int s = 0;
        if (egal(p.categorie, t.getCategorie())) s += 40;
        if (egal(p.couleur, t.getCouleur())) s += 20;
        if (egal(p.marque, t.getMarque())) s += 20;
        if (egal(p.lieu, t.getLieu())) s += 10;
        if (p.datePerte != null && t.getDateDepot() != null) {
            long jours = ChronoUnit.DAYS.between(p.datePerte, t.getDateDepot().toLocalDate());
            if (jours >= 0 && jours <= 3) s += 10;
        }
        return s;
    }

    public List<Resultat> top3(ObjetPerdu p, List<ObjetTrouve> trouves) {
        return trouves.stream()
                .filter(t -> "DISPONIBLE".equals(t.getStatut()))
                .map(t -> new Resultat(t, score(p, t)))
                .filter(r -> r.score() > 0)
                .sorted(Comparator.comparingInt(Resultat::score).reversed())
                .limit(3)
                .toList();
    }

    private static boolean egal(String a, String b) {
        return a != null && b != null && !a.isBlank() && a.trim().equalsIgnoreCase(b.trim());
    }
}