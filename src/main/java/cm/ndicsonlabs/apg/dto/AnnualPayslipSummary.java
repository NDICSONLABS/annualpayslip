package cm.ndicsonlabs.apg.dto;

public interface AnnualPayslipSummary {
    String getSerialNumber();
    String getName();
    String getCategory();
    String getCnpsNo();
    String getYear();
    Integer getTotalDaysWorked();
    Double getTotalBasicSalary();
    Double getTotalSeniorityBonus();
    Double getTotalRent();
    Double getTotalGrossSalary();
    Double getTotalSocialInsuranceTax();
    Double getTotalPersonalIncomeTax();
    Double getTotalAdditionalCouncilTax();
    Double getTotalCrtvTax();
    Double getTotalLandBankTax();
    Double getTotalLocalDevelopmentTax();
}