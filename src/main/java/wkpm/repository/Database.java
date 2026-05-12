package wkpm.repository;

import wkpm.util.AppConfig;
import java.sql.*;

public class Database {

    private final AppConfig config;

    public Database(AppConfig config) {
        this.config = config;
        initSchema();
    }

    /** Returns a new open Connection with foreign keys enabled. Caller must close it. */
    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(
                "jdbc:sqlite:" + config.getDbPath().toAbsolutePath());
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    private void initSchema() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS people (
                    service_no  TEXT PRIMARY KEY,
                    rank        TEXT NOT NULL,
                    last_name   TEXT NOT NULL,
                    first_name  TEXT NOT NULL,
                    expiry_date TEXT,
                    is_officer  INTEGER NOT NULL DEFAULT 0
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS keys (
                    key_id        TEXT PRIMARY KEY,
                    building_name TEXT NOT NULL,
                    is_available  INTEGER NOT NULL DEFAULT 1,
                    issued_to     TEXT REFERENCES people(service_no),
                    issued_date   TEXT,
                    returned_by   TEXT REFERENCES people(service_no),
                    returned_date TEXT,
                    verified_by   TEXT REFERENCES people(service_no)
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS key_authorisations (
                    service_no TEXT NOT NULL REFERENCES people(service_no),
                    key_id     TEXT NOT NULL REFERENCES keys(key_id),
                    PRIMARY KEY (service_no, key_id)
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS key_logs (
                    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
                    key_id             TEXT NOT NULL,
                    action             TEXT NOT NULL,
                    timestamp          TEXT NOT NULL,
                    person_service_no  TEXT NOT NULL,
                    officer_service_no TEXT NOT NULL
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS visitors (
                    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
                    escorting_service_no TEXT,
                    escorting_name       TEXT,
                    contact_no           TEXT,
                    destination          TEXT,
                    v_name               TEXT NOT NULL,
                    v_dob                TEXT,
                    v_nationality        TEXT,
                    v_id_type            TEXT,
                    v_pass_no            TEXT,
                    v_rego               TEXT,
                    time_in              TEXT,
                    time_out             TEXT
                )""");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialise database schema: " + e.getMessage(), e);
        }
    }
}
