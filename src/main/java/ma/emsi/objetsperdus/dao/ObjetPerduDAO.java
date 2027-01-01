package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.model.ObjetPerdu;
import java.sql.*;
import java.util.List;

public class ObjetPerduDAO {
    public void insert(ObjetPerdu o) throws SQLException {
        Db.modifier("INSERT INTO objet_perdu (etudiant_id, categorie, couleur, marque, description, lieu, date_perte) VALUES (?, ?, ?, ?, ?, ?, ?)",
                o.etudiantId, o.categorie, o.couleur, o.marque, o.description, o.lieu, o.datePerte);
    }
    public List<ObjetPerdu> findAll() throws SQLException {
        return Db.lister("SELECT * FROM objet_perdu ORDER BY date_perte DESC", ObjetPerduDAO::lire);
    }
    public void updateStatut(int id, String statut) throws SQLException {
        Db.modifier("UPDATE objet_perdu SET statut = ? WHERE id = ?", statut, id);
    }
    private static ObjetPerdu lire(ResultSet r) throws SQLException {
        ObjetPerdu o = new ObjetPerdu();
        o.id = r.getInt("id");
        o.etudiantId = r.getInt("etudiant_id");
        o.categorie = r.getString("categorie");
        o.couleur = r.getString("couleur");
        o.marque = r.getString("marque");
        o.description = r.getString("description");
        o.lieu = r.getString("lieu");
        o.datePerte = r.getDate("date_perte").toLocalDate();
        o.statut = r.getString("statut");
        return o;
    }
}