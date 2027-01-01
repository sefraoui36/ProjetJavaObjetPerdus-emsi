package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.model.Restitution;
import java.sql.SQLException;
import java.util.List;

public class RestitutionDAO {
    public void insert(int reclamationId, String typePiece, String numero) throws SQLException {
        Db.modifier("INSERT INTO restitution (reclamation_id, type_piece, numero_piece) VALUES (?, ?, ?)",
                reclamationId, typePiece, numero);
    }
    public List<Restitution> findAll() throws SQLException {
        return Db.lister("SELECT * FROM restitution ORDER BY date_restitution DESC", r -> new Restitution(
                r.getInt("id"), r.getInt("reclamation_id"), r.getString("type_piece"),
                r.getString("numero_piece"), r.getTimestamp("date_restitution").toLocalDateTime()));
    }
}