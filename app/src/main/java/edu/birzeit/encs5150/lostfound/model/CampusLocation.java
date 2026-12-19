package edu.birzeit.encs5150.lostfound.model;

/** One row of the CampusLocation table. */
public class CampusLocation {

    private long id;
    private String name;
    private String areaDescription;
    private boolean active = true;
    private long serverId;
    private String syncStatus;

    public CampusLocation() {
    }

    public CampusLocation(long id, String name, String areaDescription, boolean active) {
        this.id = id;
        this.name = name;
        this.areaDescription = areaDescription;
        this.active = active;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAreaDescription() { return areaDescription; }
    public void setAreaDescription(String areaDescription) { this.areaDescription = areaDescription; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public long getServerId() { return serverId; }
    public void setServerId(long serverId) { this.serverId = serverId; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    @Override
    public String toString() { return name; }
}
