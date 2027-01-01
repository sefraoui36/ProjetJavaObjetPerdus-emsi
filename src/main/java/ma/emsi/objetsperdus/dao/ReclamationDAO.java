package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.model.Reclamation;
import java.sql.*;
import java.util.List;

public class ReclamationDAO {
    public void insert(int objetId, int etudiantId, String justification) throws SQLException {
        Db.modifier("INSERT INTO reclamation (objet_trouve_id, etudiant_id, justification) VALUES (?, ?, ?)",
                objetId, etudiantId, justification);
    }
    public List<Reclamation> findByStatut(String statut) throws SQLException {
        return Db.lister("SELECT * FROM reclamation WHERE statut = ?", ReclamationDAO::lire, statut);
    }
    public Reclamation findById(int id) throws SQLException {
        return Db.lister("SELECT * FROM reclamation WHERE id = ?", ReclamationDAO::lire, id)
                .stream().findFirst().orElse(null);
    }
    public int compterEnAttente(int etudiantId) throws SQLException {
        return Db.lister("SELECT COUNT(*) FROM reclamation WHERE etudiant_id = ? AND statut = 'EN_ATTENTE'",
                r -> r.getInt(1), etudiantId).get(0);
    }
    public void updateStatut(int id, String statut) throws SQLException {
        Db.modifier("UPDATE reclamation SET statut = ? WHERE id = ?", statut, id);
    }
    private static Reclamation lire(ResultSet r) throws SQLException {
        return new Reclamation(r.getInt("id"), r.getInt("objet_trouve_id"), r.getInt("etudiant_id"),
                r.getString("justification"), r.getString("statut"));
    }
}