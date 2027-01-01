package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.model.Lieu;
import java.sql.SQLException;
import java.util.List;

public class LieuDAO {
    public void insert(String nom) throws SQLException {
        Db.modifier("INSERT INTO lieu (nom) VALUES (?)", nom);
    }
    public List<Lieu> findAll() throws SQLException {
        return Db.lister("SELECT * FROM lieu ORDER BY nom", r -> new Lieu(r.getInt("id"), r.getString("nom")));
    }
    public void delete(int id) throws SQLException {
        Db.modifier("DELETE FROM lieu WHERE id = ?", id);
    }
}