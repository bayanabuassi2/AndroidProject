package edu.birzeit.encs5150.lostfound.api.models;

import jakarta.persistence.*;

/**
 * A predefined campus area (never an exact private location).
 */
@Entity
@Table(name = "campus_locations")
public class CampusLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(length = 255)
    private String areaDescription;

    @Column(nullable = false)
    private Boolean active = true;

    public CampusLocation() {
        super();
    }

    public CampusLocation(String name, String areaDescription) {
        this.name = name;
        this.areaDescription = areaDescription;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAreaDescription() { return areaDescription; }
    public void setAreaDescription(String areaDescription) { this.areaDescription = areaDescription; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
