package ma.emsi.objetsperdus.service;

import ma.emsi.objetsperdus.dao.Db;
import java.sql.SQLException;
import java.util.List;

public class StatistiqueService {
    public double tauxRestitution() throws SQLException {
        return Db.lister("SELECT COALESCE(100 * AVG(statut = 'RESTITUE'), 0) FROM objet_trouve",
                r -> r.getDouble(1)).get(0);
    }
    public List<String> zonesDePerte() throws SQLException {
        return Db.lister("SELECT lieu, COUNT(*) n FROM objet_perdu GROUP BY lieu ORDER BY n DESC",
                r -> r.getString(1) + " : " + r.getInt(2));
    }
    public double delaiMoyenJours() throws SQLException {
        return Db.lister("SELECT COALESCE(AVG(DATEDIFF(s.date_restitution, o.date_depot)), 0) "
                + "FROM restitution s JOIN reclamation r ON r.id = s.reclamation_id "
                + "JOIN objet_trouve o ON o.id = r.objet_trouve_id", r -> r.getDouble(1)).get(0);
    }
    /** Archive les objets disponibles depuis plus de 90 jours. */
    public int archiver() throws SQLException {
        return Db.modifier("UPDATE objet_trouve SET statut = 'ARCHIVE' "
                + "WHERE statut = 'DISPONIBLE' AND date_depot < NOW() - INTERVAL 90 DAY");
    }
}