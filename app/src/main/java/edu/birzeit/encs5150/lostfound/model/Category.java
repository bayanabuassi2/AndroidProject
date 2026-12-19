package edu.birzeit.encs5150.lostfound.model;

/** One row of the Category table. */
public class Category {

    private long id;
    private String name;
    private boolean active = true;
    private long serverId;
    private String syncStatus;

    public Category() {
    }

    public Category(long id, String name, boolean active) {
        this.id = id;
        this.name = name;
        this.active = active;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public long getServerId() { return serverId; }
    public void setServerId(long serverId) { this.serverId = serverId; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    /** The Spinner (ArrayAdapter) shows this text. */
    @Override
    public String toString() { return name; }
}
