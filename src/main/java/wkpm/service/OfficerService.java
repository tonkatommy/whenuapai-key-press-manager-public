package wkpm.service;

import wkpm.model.Officer;
import wkpm.repository.OfficerRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OfficerService {

    private final OfficerRepository repo;

    public OfficerService(OfficerRepository repo) { this.repo = repo; }

    public List<Officer> getAllOfficers() {
        try { return repo.findAll(); }
        catch (SQLException e) { throw new RuntimeException("Failed to load officers", e); }
    }

    public Optional<Officer> findByServiceNo(String serviceNo) {
        try { return repo.findByServiceNo(serviceNo); }
        catch (SQLException e) { throw new RuntimeException("Failed to find officer", e); }
    }

    public void save(Officer officer) {
        try { repo.save(officer); }
        catch (SQLException e) { throw new RuntimeException("Failed to save officer", e); }
    }

    public void delete(String serviceNo) {
        try { repo.delete(serviceNo); }
        catch (SQLException e) { throw new RuntimeException("Failed to delete officer", e); }
    }
}
