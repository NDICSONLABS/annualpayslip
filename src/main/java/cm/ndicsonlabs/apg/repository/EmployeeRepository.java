package cm.ndicsonlabs.apg.repository;

import cm.ndicsonlabs.apg.dto.AnnualPayslipSummary;
import cm.ndicsonlabs.apg.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    @Query(value = """
        SELECT
            CAST(e.serial_number AS CHAR) AS serialNumber,
            CAST(e.category AS CHAR) AS category,
            e.name AS name,
            e.cnps AS cnpsNo,
            SUBSTRING(i.period, 7, 4) AS year,
            SUM(i.days_worked) AS totalDaysWorked,
            SUM(i.basic_salary) AS totalBasicSalary,
            SUM(i.seniority_bonus) AS totalSeniorityBonus,
            SUM(i.gross_salary) AS totalGrossSalary,
            SUM(i.rent) AS totalRent,
            SUM(t.social_insurance_tax) AS totalSocialInsuranceTax,
            SUM(t.personal_income_tax) AS totalPersonalIncomeTax,
            SUM(t.additional_council_tax) AS totalAdditionalCouncilTax,
            SUM(t.crtv_tax) AS totalCrtvTax,
            SUM(t.land_bank_tax) AS totalLandBankTax,
            SUM(t.local_development_tax) AS totalLocalDevelopmentTax
            FROM employees e
            JOIN income_information i ON e.serial_number = i.serial_number
            JOIN tax_information t ON e.serial_number = t.serial_number AND i.period = t.period
            WHERE SUBSTRING(i.period, 7, 4) = :targetYear
            GROUP BY serialNumber, name, year, category, cnpsNo;
            """, nativeQuery = true)
    List<AnnualPayslipSummary> getAnnualPayslipSummariesByYear(@Param("targetYear") String targetYear);
    @Query(value = """
        SELECT
            CAST(e.serial_number AS CHAR) AS serialNumber,
            CAST(e.category AS CHAR) AS category,
            e.name AS name,
            e.cnps AS cnpsNo,
            SUBSTRING(i.period, 7, 4) AS year,
            SUM(i.days_worked) AS totalDaysWorked,
            SUM(i.basic_salary) AS totalBasicSalary,
            SUM(i.seniority_bonus) AS totalSeniorityBonus,
            SUM(i.gross_salary) AS totalGrossSalary,
            SUM(i.rent) AS totalRent,
            SUM(t.social_insurance_tax) AS totalSocialInsuranceTax,
            SUM(t.personal_income_tax) AS totalPersonalIncomeTax,
            SUM(t.additional_council_tax) AS totalAdditionalCouncilTax,
            SUM(t.crtv_tax) AS totalCrtvTax,
            SUM(t.land_bank_tax) AS totalLandBankTax,
            SUM(t.local_development_tax) AS totalLocalDevelopmentTax
    FROM employees e
    JOIN income_information i ON e.serial_number = i.serial_number
    JOIN tax_information t ON e.serial_number = t.serial_number AND i.period = t.period
    WHERE SUBSTRING(i.period, 7, 4) = :targetYear AND e.serial_number = :serialNumber
    GROUP BY serialNumber, name, year, category, cnpsNo;
    """, nativeQuery = true)
    List<AnnualPayslipSummary> getSingleAnnualPayslipSummary(
            @org.springframework.data.repository.query.Param("targetYear") String targetYear,
            @org.springframework.data.repository.query.Param("serialNumber") Integer serialNumber);

    // Get all employees for the UI Dropdown
    @Query("SELECT e FROM Employee e ORDER BY e.name")
    List<Employee> findAllOrderedByName();

    // Dashboard Metric: Total Employees
    @Query(value = "SELECT COUNT(DISTINCT serial_number) FROM employees", nativeQuery = true)
    long countTotalEmployees();

    // Add a helper query to fetch available years for the UI Dropdown
    @Query(value = "SELECT DISTINCT SUBSTRING(period, 7, 4) FROM income_information ORDER BY SUBSTRING(period, 7, 4) DESC", nativeQuery = true)
    List<String> findAvailableYears();
//    @Query(value = """
//        SELECT
//            CAST(e.serial_number AS CHAR) AS serialNumber,
//            e.name AS name,
//            SUBSTRING(i.period, 7, 4) AS year,
//            SUM(i.days_worked) AS totalDaysWorked,
//            SUM(i.basic_salary) AS totalBasicSalary,
//            SUM(i.seniority_bonus) AS totalSeniorityBonus,
//            SUM(i.gross_salary) AS totalGrossSalary,
//            SUM(t.social_insurance_tax) AS totalSocialInsuranceTax,
//            SUM(t.personal_income_tax) AS totalPersonalIncomeTax,
//            SUM(t.additional_council_tax) AS totalAdditionalCouncilTax,
//            SUM(t.crtv_tax) AS totalCrtvTax,
//            SUM(t.land_bank_tax) AS totalLandBankTax,
//            SUM(t.local_development_tax) AS totalLocalDevelopmentTax
//        FROM employees e
//        JOIN income_information i ON e.serial_number = i.serial_number
//        JOIN tax_information t ON e.serial_number = t.serial_number AND i.period = t.period
//        GROUP BY e.serial_number, e.name
//    """, nativeQuery = true)
//    List<AnnualPayslipSummary> getAnnualPayslipSummaries();
}