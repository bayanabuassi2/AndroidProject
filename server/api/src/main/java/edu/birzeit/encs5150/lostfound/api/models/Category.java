package edu.birzeit.encs5150.lostfound.api.models;

import jakarta.persistence.*;

/**
 * An item category such as "Electronics" or "Keys".
 * Same idea as the User class in Exp 10: @Entity = one MySQL table.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String name;

    @Column(nullable = false)
    private Boolean active = true;

    public Category() {
        super();
    }

    public Category(String name) {
        this.name = name;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
