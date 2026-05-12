package wkpm.service;

import wkpm.model.*;
import wkpm.repository.*;
import wkpm.util.CardScanParser;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class KeyService {

    private static final SimpleDateFormat DISPLAY = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final KeyRepository keyRepo;
    private final PersonRepository personRepo;
    private final LogService logService;

    public KeyService(KeyRepository keyRepo, PersonRepository personRepo, LogService logService) {
        this.keyRepo = keyRepo;
        this.personRepo = personRepo;
        this.logService = logService;
    }

    public List<Key> getAllKeys() {
        try { return keyRepo.findAll(); }
        catch (SQLException e) { throw new RuntimeException("Failed to load keys", e); }
    }

    public Optional<Key> getKeyById(String keyId) {
        try { return keyRepo.findById(keyId); }
        catch (SQLException e) { throw new RuntimeException("Failed to load key", e); }
    }

    public List<String> getKeyLogs(String keyId) {
        try { return keyRepo.findKeyLogsForKey(keyId); }
        catch (SQLException e) { throw new RuntimeException("Failed to load key logs", e); }
    }

    public List<String> getAllKeyLogs() {
        try { return keyRepo.findAllKeyLogs(); }
        catch (SQLException e) { throw new RuntimeException("Failed to load key logs", e); }
    }

    public void issueKey(Key key, Person person, Officer officer) {
        String timestamp = DISPLAY.format(new Date());
        key.setAvailable(false);
        key.setIssuedToServiceNo(person.getServiceNo());
        key.setIssuedDate(new Date());
        key.setVerifiedByServiceNo(officer.getServiceNo());
        try {
            keyRepo.save(key);
            keyRepo.addKeyLog(key.getKeyId(), "ISSUED", timestamp,
                    person.getDetails(), officer.getBasicDetails());
        } catch (SQLException e) { throw new RuntimeException("Failed to issue key", e); }
        logService.appendMasterLog(String.format("%-12s %-10s %-20s %-30s %-20s",
                "ISSUED", "KEY " + key.getKeyId(), timestamp, person.getDetails(), officer.getBasicDetails()));
        logService.appendKeyLog(key.getKeyId(), String.format("%-12s %-18s %-35s %-20s",
                "ISSUED", timestamp, person.getDetails(), officer.getBasicDetails()));
    }

    public void issueKeys(List<Key> keys, Person person, Officer officer) {
        for (Key key : keys) {
            if (key.isAvailable()) issueKey(key, person, officer);
        }
    }

    public void returnKey(Key key, Person person, Officer officer) {
        String timestamp = DISPLAY.format(new Date());
        key.setAvailable(true);
        key.setReturnedByServiceNo(person.getServiceNo());
        key.setReturnedDate(new Date());
        key.setIssuedToServiceNo(null);
        key.setVerifiedByServiceNo(officer.getServiceNo());
        try {
            keyRepo.save(key);
            keyRepo.addKeyLog(key.getKeyId(), "RETURNED", timestamp,
                    person.getDetails(), officer.getBasicDetails());
        } catch (SQLException e) { throw new RuntimeException("Failed to return key", e); }
        logService.appendMasterLog(String.format("%-12s %-10s %-20s %-30s %-20s",
                "RETURNED", "KEY " + key.getKeyId(), timestamp, person.getDetails(), officer.getBasicDetails()));
        logService.appendKeyLog(key.getKeyId(), String.format("%-12s %-18s %-35s %-20s",
                "RETURNED", timestamp, person.getDetails(), officer.getBasicDetails()));
    }

    public void returnKeys(List<Key> keys, Person person, Officer officer) {
        for (Key key : keys) {
            if (!key.isAvailable()) returnKey(key, person, officer);
        }
    }

    /**
     * Searches by service number first (after parsing mag stripe input),
     * then falls back to last-name search returning a list.
     * Returns a list: empty = not found, size 1 = exact match, size > 1 = name ambiguity.
     */
    public List<Person> searchPersonByInput(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) return List.of();
        String serviceNo = CardScanParser.convertToServiceNo(rawInput);
        try {
            Optional<Person> exact = personRepo.findByServiceNo(serviceNo);
            if (exact.isPresent()) return List.of(exact.get());
            // Try trimming last char (some scanners add a trailing character)
            if (serviceNo.length() > 1) {
                exact = personRepo.findByServiceNo(serviceNo.substring(0, serviceNo.length() - 1));
                if (exact.isPresent()) return List.of(exact.get());
            }
            return personRepo.findByLastName(rawInput.trim());
        } catch (SQLException e) {
            throw new RuntimeException("Person search failed", e);
        }
    }
}
