package wkpm.model;

public class Contractor implements Comparable<Contractor> {
    private String service;
    private String serviceNo;
    private String rank;
    private String name;
    private String destination;

    public Contractor() { this("-", "-", "-", "-", "-"); }
    public Contractor(String service, String rank, String name, String serviceNo, String destination) {
        this.service = service;
        this.rank = rank.toUpperCase();
        this.name = name;
        this.serviceNo = serviceNo.toUpperCase();
        this.destination = destination;
    }

    public String getService() { return service; }
    public void setService(String v) { this.service = v; }
    public String getServiceNo() { return serviceNo; }
    public void setServiceNo(String v) { this.serviceNo = v.toUpperCase(); }
    public String getRank() { return rank; }
    public void setRank(String v) { this.rank = v.toUpperCase(); }
    public String getName() { return name; }
    public void setName(String v) { this.name = v; }
    public String getDestination() { return destination; }
    public void setDestination(String v) { this.destination = v; }

    public String getDetails() { return serviceNo + " " + rank + " " + name; }

    @Override
    public String toString() {
        return String.format("%-8s %-12s %-20s %-20s", rank, serviceNo, name, destination);
    }

    @Override
    public int compareTo(Contractor o) {
        return name.compareToIgnoreCase(o.name);
    }
}
