package wkpm.model;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Visitor implements Comparable<Visitor> {
    private int id;
    private String escortingServiceNo;
    private String escortingName;
    private String contactNo;
    private String destination;
    private String vName;
    private String vDob;
    private String vNationality;
    private String vIdType;
    private String vPassNo;
    private String vRego;
    private Date timeIn;
    private Date timeOut;

    private static final SimpleDateFormat DISPLAY = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public Visitor() {}

    public int getId() { return id; }
    public void setId(int v) { this.id = v; }
    public String getEscortingServiceNo() { return escortingServiceNo; }
    public void setEscortingServiceNo(String v) { this.escortingServiceNo = v; }
    public String getEscortingName() { return escortingName; }
    public void setEscortingName(String v) { this.escortingName = v; }
    public String getContactNo() { return contactNo; }
    public void setContactNo(String v) { this.contactNo = v; }
    public String getDestination() { return destination; }
    public void setDestination(String v) { this.destination = v; }
    public String getVName() { return vName; }
    public void setVName(String v) { this.vName = v; }
    public String getVDob() { return vDob; }
    public void setVDob(String v) { this.vDob = v; }
    public String getVNationality() { return vNationality; }
    public void setVNationality(String v) { this.vNationality = v; }
    public String getVIdType() { return vIdType; }
    public void setVIdType(String v) { this.vIdType = v; }
    public String getVPassNo() { return vPassNo; }
    public void setVPassNo(String v) { this.vPassNo = v; }
    public String getVRego() { return vRego; }
    public void setVRego(String v) { this.vRego = v != null ? v.toUpperCase() : v; }
    public Date getTimeIn() { return timeIn; }
    public void setTimeIn(Date v) { this.timeIn = v; }
    public Date getTimeOut() { return timeOut; }
    public void setTimeOut(Date v) { this.timeOut = v; }

    public String toDisplayString() {
        String in = timeIn != null ? DISPLAY.format(timeIn) : "-";
        String out = timeOut != null ? DISPLAY.format(timeOut) : "-";
        return String.format("%-30s %-12s %-20s %-20s %-12s %-20s %-20s %-8s %-10s %-18s %-18s",
                escortingServiceNo + " " + escortingName, contactNo, destination,
                vName, vDob, vNationality, vIdType, vPassNo, vRego, in, out);
    }

    public String toSignOutString() {
        return String.format("%-20s %-12s %-20s %-20s %-6s %-8s",
                vName, vDob, vNationality, vIdType, vPassNo, vRego);
    }

    public String toCsvString() {
        String in = timeIn != null ? DISPLAY.format(timeIn) : "-";
        String out = timeOut != null ? DISPLAY.format(timeOut) : "-";
        return escortingServiceNo + "," + escortingName + "," + contactNo + "," + destination
                + "," + vName + "," + vDob + "," + vNationality + "," + vIdType
                + "," + vPassNo + "," + vRego + "," + in + "," + out;
    }

    @Override
    public String toString() { return toDisplayString(); }

    @Override
    public int compareTo(Visitor o) {
        int c = vName != null ? vName.compareToIgnoreCase(o.vName) : 0;
        return c != 0 ? c : (vDob != null ? vDob.compareTo(o.vDob) : 0);
    }
}
