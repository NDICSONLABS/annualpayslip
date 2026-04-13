package cm.ndicsonlabs.apg.service;

import cm.ndicsonlabs.apg.dto.AnnualPayslipSummary;
import cm.ndicsonlabs.apg.common.CurrencyFormatter;
import cm.ndicsonlabs.apg.entity.CompanySettings;
import cm.ndicsonlabs.apg.repository.CompanySettingsRepository;
import cm.ndicsonlabs.apg.repository.EmployeeRepository;
import cm.ndicsonlabs.apg.dto.EmployeePayslip;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final EmployeeRepository employeeRepository;
    private final CompanySettingsRepository settingsRepository;

    @Autowired
    public ReportService(EmployeeRepository employeeRepository, CompanySettingsRepository settingsRepository) {
        this.employeeRepository = employeeRepository;
        this.settingsRepository = settingsRepository;
    }
    // 1. Generate for ALL employees
    public byte[] generateAnnualPayslipsPdf(String year) throws Exception {
        List<AnnualPayslipSummary> summaries = employeeRepository.getAnnualPayslipSummariesByYear(year);
        if (summaries.isEmpty()) throw new RuntimeException("No data found for year: " + year);
        return buildPdfFromSummaries(summaries, year);
    }

    // 2. Generate for a SINGLE employee
    public byte[] generateSingleAnnualPayslipPdf(String year, Integer serialNumber) throws Exception {
        List<AnnualPayslipSummary> summaries = employeeRepository.getSingleAnnualPayslipSummary(year, serialNumber);
        if (summaries.isEmpty()) throw new RuntimeException("No data found for employee in year: " + year);
        return buildPdfFromSummaries(summaries, year);
    }

    // 3. Shared Internal PDF Builder logic
    private byte[] buildPdfFromSummaries(List<AnnualPayslipSummary> summaries, String year) throws Exception {

        // Fetch Settings
        CompanySettings settings = settingsRepository.findById(1L).orElse(new CompanySettings());

        if (summaries.isEmpty()) throw new RuntimeException("No data found for year: " + year);

        List<EmployeePayslip> dataList = summaries.stream().map(summary -> {
            EmployeePayslip payslip = new EmployeePayslip();
            payslip.setEmployeeName(summary.getName());
            payslip.setCnpsNo(summary.getCnpsNo());
            payslip.setSerialNumber(summary.getSerialNumber());
            payslip.setCategory(summary.getCategory());
            payslip.setTotalDaysWorked(summary.getTotalDaysWorked() != null ? summary.getTotalDaysWorked() : 0);
            payslip.setTotalBasicSalary(formatCurrency(summary.getTotalBasicSalary()));
            payslip.setTotalSeniorityBonus(formatCurrency(summary.getTotalSeniorityBonus()));
            payslip.setTotalRent(summary.getTotalRent() != null ? formatCurrency(summary.getTotalRent()) :"0");
            payslip.setTotalGrossSalary(formatCurrency(summary.getTotalGrossSalary()));
            payslip.setTotalSocialInsuranceTax(formatCurrency(summary.getTotalSocialInsuranceTax()));
            payslip.setTotalPersonalIncomeTax(formatCurrency(summary.getTotalPersonalIncomeTax()));
            payslip.setTotalAdditionalCouncilTax(formatCurrency(summary.getTotalAdditionalCouncilTax()));
            payslip.setTotalLandBankTax(formatCurrency(summary.getTotalLandBankTax()));
            payslip.setTotalCrtvTax(formatCurrency(summary.getTotalCrtvTax()));
            payslip.setTotalLocalDevelopmentTax(formatCurrency(summary.getTotalLocalDevelopmentTax()));

            double totalTaxes = getSafeDouble(summary.getTotalSocialInsuranceTax()) +
                    getSafeDouble(summary.getTotalPersonalIncomeTax()) +
                    getSafeDouble(summary.getTotalAdditionalCouncilTax()) +
                    getSafeDouble(summary.getTotalLandBankTax()) +
                    getSafeDouble(summary.getTotalCrtvTax()) +
                    getSafeDouble(summary.getTotalLocalDevelopmentTax());

            payslip.setTotalTaxDeductions(formatCurrency(totalTaxes));
            double netSalary = getSafeDouble(summary.getTotalGrossSalary()) - totalTaxes;
            payslip.setAnnualNetSalary(formatCurrency(netSalary));
            return payslip;
        }).collect(Collectors.toList());

//        InputStream reportStream = new ClassPathResource("reports/apayslip.jrxml").getInputStream();
        InputStream reportStream = new ClassPathResource("reports/anual_payslip.jrxml").getInputStream();
        String leftLogoImage = new ClassPathResource("images/img_left.png").getPath();
        String rightLogoImage = new ClassPathResource("images/img_right.png").getPath();
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
        Map<String, Object> parameters = new HashMap<>();

        // Dynamically populate report parameters
        String refPrefix = settings.getReferencePrefix() != null ? "12" + year+settings.getReferencePrefix() : "12" + year+"/";
        parameters.put("REF", refPrefix);
        parameters.put("ECNPS", settings.getEmployerCnps() != null ? settings.getEmployerCnps() : "N/A");
        parameters.put("PAYPERIOD", "01/01/" + year + " - 31/12/" + year);
        parameters.put("VALIDPERIOD", "31/12/" + year);

        // Optional: Pass Company Name to Jasper if you add it to the JRXML later
        parameters.put("COMPANY_NAME", settings.getCompanyName());
        parameters.put("HEADER_IMAGE_RIGHT", rightLogoImage);
        parameters.put("HEADER_IMAGE_LEFT", leftLogoImage);
//        parameters.put("REF", "122025/00");
//        parameters.put("ECNPS", "0112044-000-J");
//        parameters.put("PAYPERIOD", "01/01/2025 - 31/12/2025");
//        parameters.put("VALIDPERIOD", "31/12/2025");

        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
//    public byte[] generateAnnualPayslipsPdf(String year) throws Exception {
//        // Fetch Settings
//        CompanySettings settings = settingsRepository.findById(1L).orElse(new CompanySettings());
//
//        List<AnnualPayslipSummary> summaries = employeeRepository.getAnnualPayslipSummariesByYear(year);
//
//        if (summaries.isEmpty()) throw new RuntimeException("No data found for year: " + year);
//
//        List<EmployeePayslip> dataList = summaries.stream().map(summary -> {
//            EmployeePayslip payslip = new EmployeePayslip();
//            payslip.setEmployeeName(summary.getName());
//            payslip.setCnpsNo(summary.getCnpsNo());
//            payslip.setSerialNumber(summary.getSerialNumber());
//            payslip.setCategory(summary.getCategory());
//            payslip.setTotalDaysWorked(summary.getTotalDaysWorked() != null ? summary.getTotalDaysWorked() : 0);
//            payslip.setTotalBasicSalary(formatCurrency(summary.getTotalBasicSalary()));
//            payslip.setTotalSeniorityBonus(formatCurrency(summary.getTotalSeniorityBonus()));
//            payslip.setTotalRent(summary.getTotalRent() != null ? formatCurrency(summary.getTotalRent()) :"0");
//            payslip.setTotalGrossSalary(formatCurrency(summary.getTotalGrossSalary()));
//            payslip.setTotalSocialInsuranceTax(formatCurrency(summary.getTotalSocialInsuranceTax()));
//            payslip.setTotalPersonalIncomeTax(formatCurrency(summary.getTotalPersonalIncomeTax()));
//            payslip.setTotalAdditionalCouncilTax(formatCurrency(summary.getTotalAdditionalCouncilTax()));
//            payslip.setTotalLandBankTax(formatCurrency(summary.getTotalLandBankTax()));
//            payslip.setTotalCrtvTax(formatCurrency(summary.getTotalCrtvTax()));
//            payslip.setTotalLocalDevelopmentTax(formatCurrency(summary.getTotalLocalDevelopmentTax()));
//
//            double totalTaxes = getSafeDouble(summary.getTotalSocialInsuranceTax()) +
//                    getSafeDouble(summary.getTotalPersonalIncomeTax()) +
//                    getSafeDouble(summary.getTotalAdditionalCouncilTax()) +
//                    getSafeDouble(summary.getTotalLandBankTax()) +
//                    getSafeDouble(summary.getTotalCrtvTax()) +
//                    getSafeDouble(summary.getTotalLocalDevelopmentTax());
//
//            payslip.setTotalTaxDeductions(formatCurrency(totalTaxes));
//            double netSalary = getSafeDouble(summary.getTotalGrossSalary()) - totalTaxes;
//            payslip.setAnnualNetSalary(formatCurrency(netSalary));
//            return payslip;
//        }).collect(Collectors.toList());
//
////        InputStream reportStream = new ClassPathResource("reports/apayslip.jrxml").getInputStream();
//        InputStream reportStream = new ClassPathResource("reports/anual_payslip.jrxml").getInputStream();
//        String leftLogoImage = new ClassPathResource("images/img_left.png").getPath();
//        String rightLogoImage = new ClassPathResource("images/img_right.png").getPath();
//        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
//
//        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
//        Map<String, Object> parameters = new HashMap<>();
//
//        // Dynamically populate report parameters
//        String refPrefix = settings.getReferencePrefix() != null ? "12" + year+settings.getReferencePrefix() : "12" + year+"/";
//        parameters.put("REF", refPrefix);
//        parameters.put("ECNPS", settings.getEmployerCnps() != null ? settings.getEmployerCnps() : "N/A");
//        parameters.put("PAYPERIOD", "01/01/" + year + " - 31/12/" + year);
//        parameters.put("VALIDPERIOD", "31/12/" + year);
//
//        // Optional: Pass Company Name to Jasper if you add it to the JRXML later
//        parameters.put("COMPANY_NAME", settings.getCompanyName());
//        parameters.put("HEADER_IMAGE_RIGHT", rightLogoImage);
//        parameters.put("HEADER_IMAGE_LEFT", leftLogoImage);
////        parameters.put("REF", "122025/00");
////        parameters.put("ECNPS", "0112044-000-J");
////        parameters.put("PAYPERIOD", "01/01/2025 - 31/12/2025");
////        parameters.put("VALIDPERIOD", "31/12/2025");
//
//        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
//        return JasperExportManager.exportReportToPdf(jasperPrint);
//    }

    private String formatCurrency(Double amount) {
        if (amount == null) return "0.0 FCFA";
        return CurrencyFormatter.formatString(String.valueOf(amount));
    }

    private double getSafeDouble(Double val) {
        return val != null ? val : 0.0;
    }
}
