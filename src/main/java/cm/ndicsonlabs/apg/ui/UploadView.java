package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.service.ExcelProcessorService;
import cm.ndicsonlabs.apg.service.ReportService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;

@Route("upload-file") // Maps this view to the root URL (http://localhost:8080/)
@PageTitle("Upload & Process Files")
public class UploadView extends VerticalLayout {

    private final ExcelProcessorService excelProcessorService;
    private final ReportService reportService;

    @Autowired
    public UploadView(ExcelProcessorService excelProcessorService, ReportService reportService) {
        this.excelProcessorService = excelProcessorService;
        this.reportService = reportService;

        setupUI();
    }

    private void setupUI() {
        // Layout configuration for a desktop-like centered appearance
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Annual Payslip Generator");
        Paragraph description = new Paragraph("Upload the monthly payroll Excel sheet to process employee data, then generate the annual tax returns.");

        // 1. Upload Component Configuration
        MemoryBuffer memoryBuffer = new MemoryBuffer();
        Upload upload = new Upload(memoryBuffer);
        upload.setAcceptedFileTypes(".xlsx", ".xls");
        upload.setMaxFiles(1);
        upload.setDropLabel(new Paragraph("Drop Excel file here (.xlsx)"));

        upload.addSucceededListener(event -> {
            try {
                // Pass the input stream directly to the refactored service
                excelProcessorService.processExcelStream(memoryBuffer.getInputStream());
                showNotification("File processed and database populated successfully.", NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                e.printStackTrace();
                showNotification("Error processing file: " + e.getMessage(), NotificationVariant.LUMO_ERROR);
            }
        });

        // 2. Download Component Configuration
        Button downloadButton = new Button("Generate & Download PDF Reports");
        downloadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // Vaadin uses StreamResource for dynamic file generation
        StreamResource pdfResource = new StreamResource("annual_payslips.pdf", () -> {
            try {
                byte[] pdfBytes = reportService.generateAnnualPayslipsPdf("2025");
                return new ByteArrayInputStream(pdfBytes);
            } catch (Exception e) {
                e.printStackTrace();
                return new ByteArrayInputStream(new byte[0]); // Return empty stream on fail
            }
        });

        // Wrap the button in an Anchor to handle the file download natively in the browser
        Anchor downloadAnchor = new Anchor(pdfResource, "");
        downloadAnchor.getElement().setAttribute("download", true);
        downloadAnchor.add(downloadButton);

        // Add components to the VerticalLayout
        add(title, description, upload, downloadAnchor);
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = Notification.show(message, 5000, Notification.Position.TOP_CENTER);
        notification.addThemeVariants(variant);
    }
}