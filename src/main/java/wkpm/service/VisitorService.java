package wkpm.service;

import wkpm.model.Visitor;
import wkpm.repository.VisitorRepository;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class VisitorService {

    private final VisitorRepository repo;
    private final LogService logService;

    public VisitorService(VisitorRepository repo, LogService logService) {
        this.repo = repo;
        this.logService = logService;
    }

    public List<Visitor> getCurrentVisitors() {
        try { return repo.findCurrent(); }
        catch (SQLException e) { throw new RuntimeException("Failed to load current visitors", e); }
    }

    public List<Visitor> getVisitorLogs() {
        try { return repo.findLogs(); }
        catch (SQLException e) { throw new RuntimeException("Failed to load visitor logs", e); }
    }

    public void signIn(Visitor visitor) {
        visitor.setTimeIn(new Date());
        try { repo.save(visitor); }
        catch (SQLException e) { throw new RuntimeException("Failed to sign in visitor", e); }
        logService.appendVisitorLog(visitor.toCsvString());
    }

    public void signOut(List<Visitor> visitors) {
        Date now = new Date();
        for (Visitor v : visitors) {
            v.setTimeOut(now);
            try { repo.updateTimeOut(v.getId(), now); }
            catch (SQLException e) { throw new RuntimeException("Failed to sign out visitor", e); }
            logService.appendVisitorLog(v.toCsvString());
        }
    }
}
