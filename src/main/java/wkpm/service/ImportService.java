package wkpm.service;

import wkpm.model.*;
import wkpm.repository.*;
import wkpm.util.AesDecryptor;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;

public class ImportService {

    private final PersonRepository  personRepo;
    private final OfficerRepository officerRepo;
    private final KeyRepository     keyRepo;
    private final AesDecryptor      aes;

    public ImportService(PersonRepository personRepo, OfficerRepository officerRepo,
                         KeyRepository keyRepo, AesDecryptor aes) {
        this.personRepo  = personRepo;
        this.officerRepo = officerRepo;
        this.keyRepo     = keyRepo;
        this.aes         = aes;
    }

    public static final String SERVICE_NO_PATTERN = "[a-zA-Z][0-9]{5,7}";
    public static final String KEY_ID_PATTERN = "[0-9]{1,3}[a-zA-Z]?";

    public List<String> importPersonnel(File csv) throws IOException {
        List<String> skipped  = new ArrayList<>();
        List<Person>  people  = new ArrayList<>();
        List<Officer> officers = new ArrayList<>();
        List<String> lines = Files.readAllLines(csv.toPath(), Charset.forName("windows-1252"));
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",", -1);
            if (parts.length < 5) { skipped.add("Row " + (i+1) + ": too few columns"); continue; }
            String svcNo = parts[0].trim();
            if (!svcNo.matches(SERVICE_NO_PATTERN)) {
                skipped.add("Row " + (i+1) + ": invalid service number '" + svcNo + "'"); continue;
            }
            String rank      = parts[1].trim();
            String lastName  = parts[2].trim();
            String firstName = parts[3].trim();
            boolean isOfficer = "1".equals(parts[4].trim());
            if (isOfficer) {
                officers.add(new Officer(svcNo, rank, lastName, firstName));
            } else {
                Person p = new Person(svcNo, rank, lastName, firstName);
                for (int k = 5; k < parts.length; k++) {
                    String auth = parts[k].trim();
                    if (!auth.isEmpty()) p.addKeyAuth(auth);
                }
                p.sortKeyAuth();
                people.add(p);
            }
        }
        try {
            personRepo.replaceAll(people);
            officerRepo.replaceAll(officers);
        } catch (SQLException e) { throw new IOException("DB error during personnel import: " + e.getMessage(), e); }
        return skipped;
    }

    public List<String> importKeys(File csv) throws IOException {
        List<String> skipped = new ArrayList<>();
        List<Key> keys = new ArrayList<>();
        List<String> lines = Files.readAllLines(csv.toPath(), Charset.forName("windows-1252"));
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",", -1);
            if (parts.length < 2) { skipped.add("Row " + (i+1) + ": too few columns"); continue; }
            String keyId = parts[0].trim();
            if (!keyId.matches(KEY_ID_PATTERN)) {
                skipped.add("Row " + (i+1) + ": invalid key ID '" + keyId + "'"); continue;
            }
            keys.add(new Key(keyId.toUpperCase(), parts[1].trim()));
        }
        try { keyRepo.replaceAll(keys); }
        catch (SQLException e) { throw new IOException("DB error during key import: " + e.getMessage(), e); }
        return skipped;
    }

    public void importUpdate(File csv) throws IOException {
        List<String> lines = Files.readAllLines(csv.toPath(), Charset.forName("windows-1252"));
        boolean inKeyList = false;
        boolean inAuthList = false;
        for (String rawLine : lines) {
            if (rawLine.trim().isEmpty()) continue;
            String[] parts = rawLine.split(",", -1);
            for (int i = 0; i < parts.length; i++) {
                parts[i] = aes.decrypt(parts[i]);
            }
            if (parts[0].equals("MASTER KEY LIST")) { inKeyList = true; inAuthList = false; continue; }
            if (parts[0].equals("MASTER KEY AUTH")) { inKeyList = false; inAuthList = true; continue; }

            if (inKeyList && parts.length >= 2) {
                try { keyRepo.upsertBuilding(parts[0].trim(), parts[1].trim()); }
                catch (SQLException e) { throw new IOException("DB error upserting key: " + e.getMessage(), e); }
            } else if (inAuthList && parts.length >= 4) {
                String svcNo = parts[0].trim();
                try {
                    Optional<Person> existing = personRepo.findByServiceNo(svcNo);
                    Person p = existing.orElseGet(() -> new Person(svcNo, parts[1].trim(), parts[2].trim(), parts[3].trim()));
                    if (existing.isPresent()) {
                        p.setRank(parts[1].trim());
                        p.setLastName(parts[2].trim());
                        p.setFirstName(parts[3].trim());
                    }
                    p.clearKeyAuth();
                    for (int k = 4; k < parts.length; k++) {
                        if (!parts[k].trim().isEmpty()) p.addKeyAuth(parts[k].trim());
                    }
                    p.sortKeyAuth();
                    personRepo.save(p);
                } catch (SQLException e) { throw new IOException("DB error upserting person: " + e.getMessage(), e); }
            }
        }
    }
}
