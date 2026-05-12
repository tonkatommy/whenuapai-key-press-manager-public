package wkpm.repository;

import wkpm.model.Person;
import java.sql.*;
import java.text.*;
import java.util.*;

public class PersonRepository {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy");
    private final Database db;

    public PersonRepository(Database db) { this.db = db; }

    public List<Person> findAll() throws SQLException {
        List<Person> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT p.*, GROUP_CONCAT(ka.key_id, ',') AS auths " +
                "FROM people p LEFT JOIN key_authorisations ka ON p.service_no = ka.service_no " +
                "WHERE p.is_officer = 0 GROUP BY p.service_no ORDER BY p.last_name, p.first_name")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(fromResultSet(rs));
            }
        }
        return list;
    }

    public Optional<Person> findByServiceNo(String serviceNo) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT p.*, GROUP_CONCAT(ka.key_id, ',') AS auths " +
                "FROM people p LEFT JOIN key_authorisations ka ON p.service_no = ka.service_no " +
                "WHERE p.service_no = ? AND p.is_officer = 0 GROUP BY p.service_no")) {
            ps.setString(1, serviceNo.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fromResultSet(rs)) : Optional.empty();
            }
        }
    }

    public List<Person> findByLastName(String lastName) throws SQLException {
        List<Person> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT p.*, GROUP_CONCAT(ka.key_id, ',') AS auths " +
                "FROM people p LEFT JOIN key_authorisations ka ON p.service_no = ka.service_no " +
                "WHERE LOWER(p.last_name) = LOWER(?) AND p.is_officer = 0 GROUP BY p.service_no")) {
            ps.setString(1, lastName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(fromResultSet(rs));
            }
        }
        return list;
    }

    public void save(Person p) throws SQLException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT OR REPLACE INTO people (service_no,rank,last_name,first_name,expiry_date,is_officer) VALUES(?,?,?,?,?,0)")) {
                    ps.setString(1, p.getServiceNo());
                    ps.setString(2, p.getRank());
                    ps.setString(3, p.getLastName());
                    ps.setString(4, p.getFirstName());
                    ps.setString(5, p.getExpiryDate() != null ? DATE_FMT.format(p.getExpiryDate()) : null);
                    ps.executeUpdate();
                }
                saveKeyAuths(c, p.getServiceNo(), p.getKeyAuth());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void updateExpiryDate(String serviceNo, java.util.Date date) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE people SET expiry_date = ? WHERE service_no = ?")) {
            ps.setString(1, date != null ? DATE_FMT.format(date) : null);
            ps.setString(2, serviceNo.toUpperCase());
            ps.executeUpdate();
        }
    }

    public void delete(String serviceNo) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "DELETE FROM people WHERE service_no = ? AND is_officer = 0")) {
            ps.setString(1, serviceNo.toUpperCase());
            ps.executeUpdate();
        }
    }

    public void replaceAll(List<Person> people) throws SQLException {
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM key_authorisations WHERE service_no IN (SELECT service_no FROM people WHERE is_officer=0)");
                    st.execute("DELETE FROM people WHERE is_officer = 0");
                }
                for (Person p : people) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO people (service_no,rank,last_name,first_name,expiry_date,is_officer) VALUES(?,?,?,?,?,0)")) {
                        ps.setString(1, p.getServiceNo());
                        ps.setString(2, p.getRank());
                        ps.setString(3, p.getLastName());
                        ps.setString(4, p.getFirstName());
                        ps.setString(5, p.getExpiryDate() != null ? DATE_FMT.format(p.getExpiryDate()) : null);
                        ps.executeUpdate();
                    }
                    saveKeyAuths(c, p.getServiceNo(), p.getKeyAuth());
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void saveKeyAuths(Connection c, String serviceNo, List<String> auths) throws SQLException {
        try (PreparedStatement del = c.prepareStatement(
                "DELETE FROM key_authorisations WHERE service_no = ?")) {
            del.setString(1, serviceNo);
            del.executeUpdate();
        }
        for (String keyId : auths) {
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT OR IGNORE INTO key_authorisations (service_no, key_id) " +
                    "SELECT ?, ? WHERE EXISTS (SELECT 1 FROM keys WHERE key_id = ?)")) {
                ins.setString(1, serviceNo);
                ins.setString(2, keyId.toUpperCase());
                ins.setString(3, keyId.toUpperCase());
                ins.executeUpdate();
            }
        }
    }

    private Person fromResultSet(ResultSet rs) throws SQLException {
        Person p = new Person(rs.getString("service_no"), rs.getString("rank"),
                rs.getString("last_name"), rs.getString("first_name"));
        String expiry = rs.getString("expiry_date");
        if (expiry != null) {
            try { p.setExpiryDate(DATE_FMT.parse(expiry)); } catch (ParseException ignored) {}
        }
        String auths = rs.getString("auths");
        if (auths != null) {
            for (String auth : auths.split(",")) {
                if (!auth.isBlank()) p.addKeyAuth(auth);
            }
            p.sortKeyAuth();
        }
        return p;
    }
}
