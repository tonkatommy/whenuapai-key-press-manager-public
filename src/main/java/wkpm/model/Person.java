package wkpm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class Person {
    private String serviceNo;
    private String rank;
    private String lastName;
    private String firstName;
    private Date expiryDate;
    private List<String> keyAuth = new ArrayList<>();

    public Person() { this("-", "-", "-", "-"); }
    public Person(String serviceNo, String rank, String lastName, String firstName) {
        this.serviceNo = serviceNo.toUpperCase();
        this.rank = rank;
        this.lastName = lastName.toUpperCase();
        this.firstName = firstName;
    }

    public String getServiceNo() { return serviceNo; }
    public void setServiceNo(String v) { this.serviceNo = v.toUpperCase(); }
    public String getRank() { return rank; }
    public void setRank(String v) { this.rank = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { this.lastName = v.toUpperCase(); }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { this.firstName = v; }
    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date v) { this.expiryDate = v; }
    public List<String> getKeyAuth() { return keyAuth; }
    public void setKeyAuth(List<String> v) { this.keyAuth = new ArrayList<>(v); }
    public void addKeyAuth(String key) { keyAuth.add(key.toUpperCase()); }
    public void clearKeyAuth() { keyAuth.clear(); }
    public void sortKeyAuth() {
        Collections.sort(keyAuth);
        keyAuth.sort(Comparator.comparing(s -> Integer.parseInt(s.replaceAll("[^\\d]", ""))));
    }

    public String getDetails() { return serviceNo + " " + rank + " " + lastName + " " + firstName; }
    public String getBasicDetails() { return rank + " " + lastName + " " + firstName; }

    @Override
    public String toString() {
        return String.format("%-12s %-8s %-20s %-20s %-20s",
                serviceNo, rank, lastName, firstName, keyAuth);
    }
}
