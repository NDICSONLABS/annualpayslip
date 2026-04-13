package cm.ndicsonlabs.apg.entity;

import cm.ndicsonlabs.apg.entity.Employee;
import jakarta.persistence.*;

@Entity
@Table(name = "tax_information")
public class TaxInformation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "serial_number", referencedColumnName = "serialNumber")
    private Employee employee;

    private String period;
    private double socialInsuranceTax;
    private double personalIncomeTax;
    private double additionalCouncilTax;
    private double landBankTax;
    private double crtvTax;
    private double localDevelopmentTax;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public double getSocialInsuranceTax() { return socialInsuranceTax; }
    public void setSocialInsuranceTax(double socialInsuranceTax) { this.socialInsuranceTax = socialInsuranceTax; }
    public double getPersonalIncomeTax() { return personalIncomeTax; }
    public void setPersonalIncomeTax(double personalIncomeTax) { this.personalIncomeTax = personalIncomeTax; }
    public double getAdditionalCouncilTax() { return additionalCouncilTax; }
    public void setAdditionalCouncilTax(double additionalCouncilTax) { this.additionalCouncilTax = additionalCouncilTax; }
    public double getLandBankTax() { return landBankTax; }
    public void setLandBankTax(double landBankTax) { this.landBankTax = landBankTax; }
    public double getCrtvTax() { return crtvTax; }
    public void setCrtvTax(double crtvTax) { this.crtvTax = crtvTax; }
    public double getLocalDevelopmentTax() { return localDevelopmentTax; }
    public void setLocalDevelopmentTax(double localDevelopmentTax) { this.localDevelopmentTax = localDevelopmentTax; }
}
