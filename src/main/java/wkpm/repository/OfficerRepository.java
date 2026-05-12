package wkpm.repository;

import wkpm.model.Officer;
import java.sql.*;
import java.text.*;
import java.util.*;

public class OfficerRepository {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy");
    private final Database db;

    public OfficerRepository(Database db) { this.db = db; }

    public List<Officer> findAll() throws SQLException {
        List<Officer> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM people WHERE is_officer = 1 ORDER BY rank, last_name")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(fromResultSet(rs));
            }
        }
        return list;
    }

    public Optional<Officer> findByServiceNo(String serviceNo) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM people WHERE service_no = ? AND is_officer = 1")) {
            ps.setString(1, serviceNo.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromResultSet(rs)) : Optional.empty();
            }
        }
    }

    public void save(Officer o) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT OR REPLACE INTO people (service_no,rank,last_name,first_name,expiry_date,is_officer) VALUES(?,?,?,?,?,1)")) {
            ps.setString(1, o.getServiceNo());
            ps.setString(2, o.getRank());
            ps.setString(3, o.getLastName());
            ps.setString(4, o.getFirstName());
            ps.setString(5, o.getExpiryDate() != null ? DATE_FMT.format(o.getExpiryDate()) : null);
            ps.executeUpdate();
        }
    }

    public void replaceAll(List<Officer> officers) throws SQLException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM people WHERE is_officer = 1");
                }
                for (Officer o : officers) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO people (service_no,rank,last_name,first_name,expiry_date,is_officer) VALUES(?,?,?,?,?,1)")) {
                        ps.setString(1, o.getServiceNo());
                        ps.setString(2, o.getRank());
                        ps.setString(3, o.getLastName());
                        ps.setString(4, o.getFirstName());
                        ps.setString(5, o.getExpiryDate() != null ? DATE_FMT.format(o.getExpiryDate()) : null);
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void delete(String serviceNo) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "DELETE FROM people WHERE service_no = ? AND is_officer = 1")) {
            ps.setString(1, serviceNo.toUpperCase());
            ps.executeUpdate();
        }
    }

    private Officer fromResultSet(ResultSet rs) throws SQLException {
        Officer o = new Officer(rs.getString("service_no"), rs.getString("rank"),
                rs.getString("last_name"), rs.getString("first_name"));
        String expiry = rs.getString("expiry_date");
        if (expiry != null) {
            try { o.setExpiryDate(DATE_FMT.parse(expiry)); } catch (ParseException ignored) {}
        }
        return o;
    }
}
