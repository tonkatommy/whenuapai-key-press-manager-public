package wkpm.repository;

import wkpm.model.Visitor;
import java.sql.*;
import java.text.*;
import java.util.*;
import java.util.Date;

public class VisitorRepository {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final Database db;

    public VisitorRepository(Database db) { this.db = db; }

    public List<Visitor> findCurrent() throws SQLException {
        return query("SELECT * FROM visitors WHERE time_out IS NULL ORDER BY time_in DESC");
    }

    public List<Visitor> findLogs() throws SQLException {
        return query("SELECT * FROM visitors WHERE time_out IS NOT NULL ORDER BY time_out DESC");
    }

    public void save(Visitor v) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO visitors (escorting_service_no, escorting_name, contact_no, destination, " +
                "v_name, v_dob, v_nationality, v_id_type, v_pass_no, v_rego, time_in, time_out) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, v.getEscortingServiceNo());
            ps.setString(2, v.getEscortingName());
            ps.setString(3, v.getContactNo());
            ps.setString(4, v.getDestination());
            ps.setString(5, v.getVName());
            ps.setString(6, v.getVDob());
            ps.setString(7, v.getVNationality());
            ps.setString(8, v.getVIdType());
            ps.setString(9, v.getVPassNo());
            ps.setString(10, v.getVRego());
            ps.setString(11, v.getTimeIn() != null ? DATE_FMT.format(v.getTimeIn()) : null);
            ps.setString(12, v.getTimeOut() != null ? DATE_FMT.format(v.getTimeOut()) : null);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) v.setId(rs.getInt(1));
            }
        }
    }

    public void updateTimeOut(int id, Date timeOut) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE visitors SET time_out = ? WHERE id = ?")) {
            ps.setString(1, DATE_FMT.format(timeOut));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private List<Visitor> query(String sql) throws SQLException {
        List<Visitor> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(fromResultSet(rs));
        }
        return list;
    }

    private Visitor fromResultSet(ResultSet rs) throws SQLException {
        Visitor v = new Visitor();
        v.setId(rs.getInt("id"));
        v.setEscortingServiceNo(rs.getString("escorting_service_no"));
        v.setEscortingName(rs.getString("escorting_name"));
        v.setContactNo(rs.getString("contact_no"));
        v.setDestination(rs.getString("destination"));
        v.setVName(rs.getString("v_name"));
        v.setVDob(rs.getString("v_dob"));
        v.setVNationality(rs.getString("v_nationality"));
        v.setVIdType(rs.getString("v_id_type"));
        v.setVPassNo(rs.getString("v_pass_no"));
        v.setVRego(rs.getString("v_rego"));
        String in = rs.getString("time_in");
        String out = rs.getString("time_out");
        try {
            if (in != null) v.setTimeIn(DATE_FMT.parse(in));
            if (out != null) v.setTimeOut(DATE_FMT.parse(out));
        } catch (ParseException ignored) {}
        return v;
    }
}
