package wkpm.repository;

import wkpm.model.Key;
import java.sql.*;
import java.text.*;
import java.util.*;

public class KeyRepository {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd.MM.yyyy HHmm");
    private final Database db;

    public KeyRepository(Database db) { this.db = db; }

    public List<Key> findAll() throws SQLException {
        List<Key> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM keys")) {
            while (rs.next()) list.add(fromResultSet(rs));
        }
        list.sort(Comparator.naturalOrder());
        return list;
    }

    public Optional<Key> findById(String keyId) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM keys WHERE key_id = ?")) {
            ps.setString(1, keyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromResultSet(rs)) : Optional.empty();
            }
        }
    }

    public List<String> findKeyLogsForKey(String keyId) throws SQLException {
        List<String> logs = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT action, timestamp, person_service_no, officer_service_no " +
                "FROM key_logs WHERE key_id = ? ORDER BY id DESC")) {
            ps.setString(1, keyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(String.format("%-12s %-18s %-35s %-20s",
                            rs.getString("action"), rs.getString("timestamp"),
                            rs.getString("person_service_no"), rs.getString("officer_service_no")));
                }
            }
        }
        return logs;
    }

    public List<String> findAllKeyLogs() throws SQLException {
        List<String> logs = new ArrayList<>();
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT key_id, action, timestamp, person_service_no, officer_service_no " +
                "FROM key_logs ORDER BY id DESC")) {
            while (rs.next()) {
                logs.add(String.format("%-12s %-10s %-20s %-30s %-20s",
                        rs.getString("action"), "KEY " + rs.getString("key_id"),
                        rs.getString("timestamp"), rs.getString("person_service_no"),
                        rs.getString("officer_service_no")));
            }
        }
        return logs;
    }

    public void save(Key key) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT OR REPLACE INTO keys " +
                "(key_id, building_name, is_available, issued_to, issued_date, returned_by, returned_date, verified_by) " +
                "VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setString(1, key.getKeyId());
            ps.setString(2, key.getBuildingName());
            ps.setInt(3, key.isAvailable() ? 1 : 0);
            ps.setString(4, key.getIssuedToServiceNo());
            ps.setString(5, key.getIssuedDate() != null ? DATE_FMT.format(key.getIssuedDate()) : null);
            ps.setString(6, key.getReturnedByServiceNo());
            ps.setString(7, key.getReturnedDate() != null ? DATE_FMT.format(key.getReturnedDate()) : null);
            ps.setString(8, key.getVerifiedByServiceNo());
            ps.executeUpdate();
        }
    }

    public void addKeyLog(String keyId, String action, String timestamp,
                          String personServiceNo, String officerServiceNo) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO key_logs (key_id, action, timestamp, person_service_no, officer_service_no) VALUES (?,?,?,?,?)")) {
            ps.setString(1, keyId);
            ps.setString(2, action);
            ps.setString(3, timestamp);
            ps.setString(4, personServiceNo);
            ps.setString(5, officerServiceNo);
            ps.executeUpdate();
        }
    }

    public void replaceAll(List<Key> keys) throws SQLException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM key_authorisations");
                    st.execute("DELETE FROM keys");
                }
                for (Key key : keys) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO keys (key_id, building_name, is_available) VALUES (?,?,1)")) {
                        ps.setString(1, key.getKeyId());
                        ps.setString(2, key.getBuildingName());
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

    public void upsertBuilding(String keyId, String buildingName) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO keys (key_id, building_name, is_available) VALUES (?,?,1) " +
                "ON CONFLICT(key_id) DO UPDATE SET building_name = excluded.building_name")) {
            ps.setString(1, keyId);
            ps.setString(2, buildingName);
            ps.executeUpdate();
        }
    }

    private Key fromResultSet(ResultSet rs) throws SQLException {
        Key k = new Key(rs.getString("key_id"), rs.getString("building_name"));
        k.setAvailable(rs.getInt("is_available") == 1);
        k.setIssuedToServiceNo(rs.getString("issued_to"));
        k.setReturnedByServiceNo(rs.getString("returned_by"));
        k.setVerifiedByServiceNo(rs.getString("verified_by"));
        String issuedDate = rs.getString("issued_date");
        if (issuedDate != null) {
            try { k.setIssuedDate(DATE_FMT.parse(issuedDate)); } catch (ParseException ignored) {}
        }
        String returnedDate = rs.getString("returned_date");
        if (returnedDate != null) {
            try { k.setReturnedDate(DATE_FMT.parse(returnedDate)); } catch (ParseException ignored) {}
        }
        return k;
    }
}
