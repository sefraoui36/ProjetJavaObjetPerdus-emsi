package ma.emsi.objetsperdus.dao;

import ma.emsi.objetsperdus.config.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Petit utilitaire JDBC partagé par les DAO. */
public final class Db {
    public interface Ligne<T> { T lire(ResultSet rs) throws SQLException; }

    public static <T> List<T> lister(String sql, Ligne<T> ligne, Object... p) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> l = new ArrayList<>();
                while (rs.next()) l.add(ligne.lire(rs));
                return l;
            }
        }
    }

    public static int modifier(String sql, Object... p) throws SQLException {
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            return ps.executeUpdate();
        }
    }
}