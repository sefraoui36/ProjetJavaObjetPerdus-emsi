package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.config.DatabaseConfig;
import ma.emsi.objetsperdus.model.ObjetTrouve;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObjetTrouveDAO {

    public void insert(ObjetTrouve obj) throws SQLException {
        String sql = "INSERT INTO objet_trouve (reference, categorie, couleur, marque, description, photo_path, lieu, date_depot, statut) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getReference());
            ps.setString(2, obj.getCategorie());
            ps.setString(3, obj.getCouleur());
            ps.setString(4, obj.getMarque());
            ps.setString(5, obj.getDescription());
            ps.setString(6, obj.getPhotoPath());
            ps.setString(7, obj.getLieu());
            ps.setTimestamp(8, Timestamp.valueOf(obj.getDateDepot()));
            ps.setString(9, obj.getStatut());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) obj.setId(rs.getInt(1));
        }
    }

    public List<ObjetTrouve> findAll() throws SQLException {
        List<ObjetTrouve> list = new ArrayList<>();
        String sql = "SELECT * FROM objet_trouve ORDER BY date_depot DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ObjetTrouve o = new ObjetTrouve();
                o.setId(rs.getInt("id"));
                o.setReference(rs.getString("reference"));
                o.setCategorie(rs.getString("categorie"));
                o.setCouleur(rs.getString("couleur"));
                o.setMarque(rs.getString("marque"));
                o.setDescription(rs.getString("description"));
                o.setPhotoPath(rs.getString("photo_path"));
                o.setLieu(rs.getString("lieu"));
                o.setDateDepot(rs.getTimestamp("date_depot").toLocalDateTime());
                o.setStatut(rs.getString("statut"));
                list.add(o);
            }
        }
        return list;
    }

    public void updateStatut(int id, String statut) throws SQLException {
        String sql = "UPDATE objet_trouve SET statut = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public ObjetTrouve findById(int id) throws SQLException {
        return findAll().stream().filter(o -> o.getId() == id).findFirst().orElse(null);
    }

    /** Un filtre null ou vide est ignoré. */
    public List<ObjetTrouve> rechercher(String categorie, String lieu, java.time.LocalDate date) throws SQLException {
        return findAll().stream()
                .filter(o -> categorie == null || categorie.isBlank() || categorie.equalsIgnoreCase(o.getCategorie()))
                .filter(o -> lieu == null || lieu.isBlank()
                        || (o.getLieu() != null && o.getLieu().toLowerCase().contains(lieu.toLowerCase())))
                .filter(o -> date == null || date.equals(o.getDateDepot().toLocalDate()))
                .toList();
    }

    public void ajouterHistorique(int objetId, String action) throws SQLException {
        Db.modifier("INSERT INTO historique (objet_trouve_id, action) VALUES (?, ?)", objetId, action);
    }

    public List<String> historique(int objetId) throws SQLException {
        return Db.lister("SELECT date_action, action FROM historique WHERE objet_trouve_id = ? ORDER BY id",
                r -> r.getString(1) + " - " + r.getString(2), objetId);
    }
}