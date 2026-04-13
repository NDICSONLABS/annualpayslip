package cm.ndicsonlabs.apg.entity;

import cm.ndicsonlabs.apg.entity.Employee;
import jakarta.persistence.*;

@Entity
@Table(name = "income_information")
public class IncomeInformation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "serial_number", referencedColumnName = "serialNumber")
    private Employee employee;

    private String period;
    private int daysWorked;
    private double basicSalary;
    private double seniorityBonus;
    private double rent;
    private double grossSalary;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public int getDaysWorked() { return daysWorked; }
    public void setDaysWorked(int daysWorked) { this.daysWorked = daysWorked; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getSeniorityBonus() { return seniorityBonus; }
    public void setSeniorityBonus(double seniorityBonus) { this.seniorityBonus = seniorityBonus; }
    public double getRent() { return rent; }
    public void setRent(double rent) { this.rent = rent; }
    public double getGrossSalary() { return grossSalary; }
    public void setGrossSalary(double grossSalary) { this.grossSalary = grossSalary; }
}