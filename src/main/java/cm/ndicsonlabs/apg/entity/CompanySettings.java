package cm.ndicsonlabs.apg.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "company_settings")
public class CompanySettings {
    @Id
    private Long id = 1L; // Single-row configuration table

    private String companyName;
    private String employerCnps;
    private String employerTaxNo;
    private String referencePrefix;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getEmployerCnps() { return employerCnps; }
    public void setEmployerCnps(String employerCnps) { this.employerCnps = employerCnps; }
    public String getEmployerTaxNo() { return employerTaxNo; }
    public void setEmployerTaxNo(String employerTaxNo) { this.employerTaxNo = employerTaxNo; }
    public String getReferencePrefix() { return referencePrefix; }
    public void setReferencePrefix(String referencePrefix) { this.referencePrefix = referencePrefix; }
}