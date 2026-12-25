package rs.reservations.catalog.internal;

import jakarta.persistence.*;
import rs.reservations.shared.BaseEntity;

/** Resurs koji se rezerviše: sala, vozilo, projektor... */
@Entity
@Table(name = "resources")
public class Resource extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "inventory_code", nullable = false, unique = true, length = 50)
    private String inventoryCode;

    @Column(length = 1000)
    private String description;

    @Column(length = 150)
    private String location;

    /** Sprat na kojem se resurs nalazi. */
    @Column(name = "floor_number")
    private Integer floorNumber;

    /** Broj mesta (za sale i vozila); može biti prazno. */
    private Integer capacity;

    /** Soft delete: resurs se ne briše, nego deaktivira – istorija rezervacija ostaje. */
    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInventoryCode() { return inventoryCode; }
    public void setInventoryCode(String inventoryCode) { this.inventoryCode = inventoryCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Integer getFloorNumber()
    {
        return floorNumber;
    }
    public void setFloorNumber(Integer floorNumber)
    {
        this.floorNumber = floorNumber;
    }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}