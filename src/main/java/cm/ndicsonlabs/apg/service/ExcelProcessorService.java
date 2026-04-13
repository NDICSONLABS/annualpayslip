package cm.ndicsonlabs.apg.service;


import cm.ndicsonlabs.apg.entity.TaxInformation;
import cm.ndicsonlabs.apg.repository.TaxInformationRepository;
import cm.ndicsonlabs.apg.entity.IncomeInformation;
import cm.ndicsonlabs.apg.repository.IncomeInformationRepository;
import cm.ndicsonlabs.apg.entity.Employee;
import cm.ndicsonlabs.apg.repository.EmployeeRepository;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@Service
public class ExcelProcessorService {

    private static final int FIRST_SHEET_INDEX = 0;
    public static final String DIPE_SHEET_NAME = "DIPE";
    public static final String DD_MM_YYYY_PATTERN = "dd/MM/yyyy";
    public static final int DIPE_SHEET_START_ROW = 6;
    private final EmployeeRepository employeeRepository;
    private final IncomeInformationRepository incomeRepository;
    private final TaxInformationRepository taxRepository;

    private static final int WORK_DAYS = 3;
    private static final int BASIC_SALARY = 4;
    private static final int SENERIORITY = 5;
    private static final int RENT = DIPE_SHEET_START_ROW;
    private static final int GROSS = 9;
    private static final int CNPS = 13;
    private static final int PIT = 14;
    private static final int ACT = 15;
    private static final int LBT = 16;
    private static final int CRTV = 17;
    private static final int LDT = 18;
    private static final int START_ROW = 4;
    private static final int DATE_ROW_INDEX = 0;
    private static final int DATE_COLUMN_INDEX = 5;

    @Autowired
    public ExcelProcessorService(EmployeeRepository employeeRepository,
                                 IncomeInformationRepository incomeRepository,
                                 TaxInformationRepository taxRepository) {
        this.employeeRepository = employeeRepository;
        this.incomeRepository = incomeRepository;
        this.taxRepository = taxRepository;
    }
    @Transactional
    public void processExcelStream(InputStream inputStream) throws Exception {
        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet dipeSheet = workbook.getSheet(DIPE_SHEET_NAME);
        Sheet sheet = workbook.getSheetAt(FIRST_SHEET_INDEX);
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

        Map<Integer, String> cnpsNumbs = generateCnpsNo(dipeSheet);
        DateFormat dateFormat = new SimpleDateFormat(DD_MM_YYYY_PATTERN);
        String period = dateFormat.format(
                sheet.getRow(DATE_ROW_INDEX)
                        .getCell(DATE_COLUMN_INDEX)
                        .getDateCellValue()
        );

        for (int i = START_ROW; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Cell serialCell = row.getCell(0);
            if (serialCell == null || serialCell.getCellType() == CellType.BLANK) break;

            int serialNumber = (int) serialCell.getNumericCellValue();
            String name = getCellValue(evaluator, row.getCell(1));
            String category = row.getCell(2) != null ? row.getCell(2).getStringCellValue() : "Unknown";

            if (serialNumber == 0 && (name == null || name.isEmpty())) break;

            String cnpsNo = cnpsNumbs.getOrDefault(serialNumber, "UNKNOWN");

            Employee employee = new Employee(serialNumber, name, category, cnpsNo);
            employee = employeeRepository.save(employee);

            insertIncomeInformation(employee, period, row);
            insertTaxInformation(employee, period, row);
        }
        workbook.close();
    }
    @Transactional
    public void processExcelFile(MultipartFile file) throws Exception {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet dipeSheet = workbook.getSheet(DIPE_SHEET_NAME);
        Sheet sheet = workbook.getSheetAt(0);
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

        Map<Integer, String> cnpsNumbs = generateCnpsNo(dipeSheet);
        DateFormat dateFormat = new SimpleDateFormat(DD_MM_YYYY_PATTERN);
        String period = dateFormat.format(sheet.getRow(DATE_ROW_INDEX).getCell(DATE_COLUMN_INDEX).getDateCellValue());

        for (int i = START_ROW; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Cell serialCell = row.getCell(0);
            if (serialCell == null || serialCell.getCellType() == CellType.BLANK) break;

            int serialNumber = (int) serialCell.getNumericCellValue();
            String name = getCellValue(evaluator, row.getCell(1));
            String category = row.getCell(2) != null ? row.getCell(2).getStringCellValue() : "Unknown";

            if (serialNumber == 0 && (name == null || name.isEmpty())) break;

            String cnpsNo = cnpsNumbs.getOrDefault(serialNumber, "UNKNOWN");

            Employee employee = new Employee(serialNumber, name, category, cnpsNo);
            employee = employeeRepository.save(employee); // Save or Update

            insertIncomeInformation(employee, period, row);
            insertTaxInformation(employee, period, row);
        }
        workbook.close();
    }

    private Map<Integer, String> generateCnpsNo(Sheet dipeSheet) {
        Map<Integer, String> cnpsNumbers = new HashMap<>();
        if(dipeSheet == null) return cnpsNumbers;

        for (int i = DIPE_SHEET_START_ROW; i < dipeSheet.getLastRowNum(); i++) {
            Row row = dipeSheet.getRow(i);
            if (row == null) break;
            Cell serialCell = row.getCell(0);
            Cell numCell = row.getCell(1);
            if(serialCell == null || numCell == null) break;

            int serial = (int) serialCell.getNumericCellValue();
            String num = numCell.getStringCellValue();
            if (serial == 0 || num == null) break;
            cnpsNumbers.put(serial, num);
        }
        return cnpsNumbers;
    }

    private void insertIncomeInformation(Employee employee, String period, Row row) {
        IncomeInformation info = new IncomeInformation();
        info.setEmployee(employee);
        info.setPeriod(period);
        info.setDaysWorked((int) getNumericValue(row.getCell(WORK_DAYS)));
        info.setBasicSalary(getNumericValue(row.getCell(BASIC_SALARY)));
        info.setSeniorityBonus(getNumericValue(row.getCell(SENERIORITY)));
        info.setRent(getNumericValue(row.getCell(RENT)));
        info.setGrossSalary(getNumericValue(row.getCell(GROSS)));
        incomeRepository.save(info);
    }

    private void insertTaxInformation(Employee employee, String period, Row row) {
        TaxInformation tax = new TaxInformation();
        tax.setEmployee(employee);
        tax.setPeriod(period);
        tax.setSocialInsuranceTax(getNumericValue(row.getCell(CNPS)));
        tax.setPersonalIncomeTax(getNumericValue(row.getCell(PIT)));
        tax.setAdditionalCouncilTax(getNumericValue(row.getCell(ACT)));
        tax.setLandBankTax(getNumericValue(row.getCell(LBT)));
        tax.setCrtvTax(getNumericValue(row.getCell(CRTV)));
        tax.setLocalDevelopmentTax(getNumericValue(row.getCell(LDT)));
        taxRepository.save(tax);
    }

    private double getNumericValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.BLANK || cell.getCellType() == CellType.ERROR) {
            return 0.0;
        }
        return cell.getNumericCellValue();
    }

    private String getCellValue(FormulaEvaluator evaluator, Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case FORMULA: return evaluator.evaluate(cell).getStringValue();
            default: return null;
        }
    }
}