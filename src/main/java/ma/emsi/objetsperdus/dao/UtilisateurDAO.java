package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.model.Utilisateur;
import java.sql.SQLException;
import java.util.List;

public class UtilisateurDAO {
    public void insert(Utilisateur u) throws SQLException {
        Db.modifier("INSERT INTO utilisateur (nom, email, role) VALUES (?, ?, ?)", u.nom(), u.email(), u.role());
    }
    public List<Utilisateur> findAll() throws SQLException {
        return Db.lister("SELECT * FROM utilisateur", r -> new Utilisateur(r.getInt("id"),
                r.getString("nom"), r.getString("email"), r.getString("role")));
    }
    public void delete(int id) throws SQLException {
        Db.modifier("DELETE FROM utilisateur WHERE id = ?", id);
    }
}