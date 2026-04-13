package cm.ndicsonlabs.apg.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    private Integer serialNumber;
    private String name;
    private String category;
    private String cnps;

    // Default Constructor
    public Employee() {}

    public Employee(Integer serialNumber, String name, String category, String cnps) {
        this.serialNumber = serialNumber;
        this.name = name;
        this.category = category;
        this.cnps = cnps;
    }

    public Integer getSerialNumber() { return serialNumber; }
    public void setSerialNumber(Integer serialNumber) { this.serialNumber = serialNumber; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCnps() { return cnps; }
    public void setCnps(String cnps) { this.cnps = cnps; }
}
