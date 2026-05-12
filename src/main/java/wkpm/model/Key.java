package wkpm.model;

import java.util.Date;

public class Key implements Comparable<Key> {
    private String keyId;
    private String buildingName;
    private boolean available;
    private String issuedToServiceNo;
    private Date issuedDate;
    private String returnedByServiceNo;
    private Date returnedDate;
    private String verifiedByServiceNo;

    public Key() {}
    public Key(String keyId, String buildingName) {
        this.keyId = keyId;
        this.buildingName = buildingName;
        this.available = true;
    }

    public String getKeyId() { return keyId; }
    public void setKeyId(String v) { this.keyId = v; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String v) { this.buildingName = v; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean v) { this.available = v; }
    public String getIssuedToServiceNo() { return issuedToServiceNo; }
    public void setIssuedToServiceNo(String v) { this.issuedToServiceNo = v; }
    public Date getIssuedDate() { return issuedDate; }
    public void setIssuedDate(Date v) { this.issuedDate = v; }
    public String getReturnedByServiceNo() { return returnedByServiceNo; }
    public void setReturnedByServiceNo(String v) { this.returnedByServiceNo = v; }
    public Date getReturnedDate() { return returnedDate; }
    public void setReturnedDate(Date v) { this.returnedDate = v; }
    public String getVerifiedByServiceNo() { return verifiedByServiceNo; }
    public void setVerifiedByServiceNo(String v) { this.verifiedByServiceNo = v; }

    @Override
    public int compareTo(Key other) {
        if (keyId == null || other.keyId == null)
            return keyId == null ? -1 : 1;
        try {
            int a = Integer.parseInt(keyId.replaceAll("[^\\d]", ""));
            int b = Integer.parseInt(other.keyId.replaceAll("[^\\d]", ""));
            return Integer.compare(a, b);
        } catch (NumberFormatException e) {
            return keyId.compareToIgnoreCase(other.keyId);
        }
    }

    @Override
    public String toString() {
        return String.format("%-6s %-30s %-10s", keyId, buildingName,
                available ? "Available" : "ISSUED");
    }
}
