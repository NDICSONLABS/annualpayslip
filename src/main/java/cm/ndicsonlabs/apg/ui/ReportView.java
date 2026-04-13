package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.repository.EmployeeRepository;
import cm.ndicsonlabs.apg.service.ReportService;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

//@Route(value = "report", layout = MainLayout.class) // Default Route
//@PageTitle("Reports | APG")
//@Menu(order = 1, title = "Generate Reports")
//public class ReportView extends VerticalLayout {
//
//    @Autowired
//    public ReportView(ReportService reportService, EmployeeRepository employeeRepository) {
//        setAlignItems(Alignment.CENTER);
//
//        H2 title = new H2("Generate Annual Reports");
//        Paragraph desc = new Paragraph("Select the payroll year to generate the consolidated annual payslips.");
//
//        ComboBox<String> yearSelector = new ComboBox<>("Payroll Year");
//
//        // Dynamically fetch available years from DB
//        List<String> availableYears = employeeRepository.findAvailableYears();
//        yearSelector.setItems(availableYears);
//
//        if (!availableYears.isEmpty()) {
//            yearSelector.setValue(availableYears.get(0)); // Default to most recent
//        } else {
//            yearSelector.setValue(String.valueOf(LocalDate.now().getYear()));
//        }
//
//        Button generateButton = new Button("Download PDF");
//        generateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//
//        // Dynamically stream the PDF based on the selected year
//        StreamResource pdfResource = new StreamResource("annual_payslips.pdf", () -> {
//            try {
//                String selectedYear = yearSelector.getValue();
//                byte[] pdfBytes = reportService.generateAnnualPayslipsPdf(selectedYear);
//                return new ByteArrayInputStream(pdfBytes);
//            } catch (Exception e) {
//                e.printStackTrace();
//                Notification.show("Generation Failed: " + e.getMessage());
//                return new ByteArrayInputStream(new byte[0]);
//            }
//        });
//
//        // Vaadin Anchor triggers the browser download natively
//        Anchor downloadAnchor = new Anchor(pdfResource, "");
//        downloadAnchor.getElement().setAttribute("download", true);
//        downloadAnchor.add(generateButton);
//
//        add(title, desc, yearSelector, downloadAnchor);
//    }
//}


//import cm.ndicsonlabs.apg.repository.EmployeeRepository;
//import cm.ndicsonlabs.apg.service.ReportService;
//import com.vaadin.flow.component.UI;
//import com.vaadin.flow.component.button.Button;
//import com.vaadin.flow.component.button.ButtonVariant;
//import com.vaadin.flow.component.combobox.ComboBox;
//import com.vaadin.flow.component.dialog.Dialog;
//import com.vaadin.flow.component.html.Anchor;
//import com.vaadin.flow.component.html.H2;
//import com.vaadin.flow.component.html.IFrame;
//import com.vaadin.flow.component.html.Paragraph;
//import com.vaadin.flow.component.notification.Notification;
//import com.vaadin.flow.component.notification.NotificationVariant;
//import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
//import com.vaadin.flow.component.orderedlayout.VerticalLayout;
//import com.vaadin.flow.router.PageTitle;
//import com.vaadin.flow.router.Route;
//import com.vaadin.flow.server.StreamResource;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.io.ByteArrayInputStream;
//import java.time.LocalDate;
//import java.util.List;
//
//@Route(value = "", layout = MainLayout.class) // Default Route
//@PageTitle("Reports | APG")
//@Menu(order = 1, title = "Generate Reports")
//public class ReportView extends VerticalLayout {
//
//    private final ReportService reportService;
//
//    @Autowired
//    public ReportView(ReportService reportService, EmployeeRepository employeeRepository) {
//        this.reportService = reportService;
//
//        setAlignItems(Alignment.CENTER);
//
//        H2 title = new H2("Generate Annual Reports");
//        Paragraph desc = new Paragraph("Select the payroll year to generate and preview the consolidated annual payslips.");
//
//        ComboBox<String> yearSelector = new ComboBox<>("Payroll Year");
//
//        // Dynamically fetch available years from DB
//        List<String> availableYears = employeeRepository.findAvailableYears();
//        yearSelector.setItems(availableYears);
//
//        if (!availableYears.isEmpty()) {
//            yearSelector.setValue(availableYears.get(0)); // Default to most recent
//        } else {
//            yearSelector.setValue(String.valueOf(LocalDate.now().getYear()));
//        }
//
//        // Changed from direct download to preview trigger
//        Button previewButton = new Button("Generate Preview");
//        previewButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//        previewButton.addClickListener(e -> openPreviewDialog(yearSelector.getValue()));
//
//        add(title, desc, yearSelector, previewButton);
//    }
//
//    private void openPreviewDialog(String year) {
//        try {
//            // 1. Generate the PDF in memory
//            byte[] pdfBytes = reportService.generateAnnualPayslipsPdf(year);
//
//            // 2. Create a Vaadin StreamResource
//            StreamResource pdfResource = new StreamResource("Annual_Payslips_" + year + ".pdf",
//                    () -> new ByteArrayInputStream(pdfBytes));
//            pdfResource.setContentType("application/pdf");
//
//            // 3. Configure the Dialog window
//            Dialog previewDialog = new Dialog();
//            previewDialog.setHeaderTitle("Report Preview - Year: " + year);
//            previewDialog.setWidth("80vw");  // 80% of viewport width
//            previewDialog.setHeight("90vh"); // 90% of viewport height
//            previewDialog.setResizable(true);
//            previewDialog.setDraggable(true);
//
//            // 4. Setup the IFrame to display the PDF natively
//            IFrame pdfViewer = new IFrame(pdfResource);
//            pdfViewer.setSizeFull();
//            // The browser's native PDF plugin will render this automatically
//            previewDialog.add(pdfViewer);
//
//            // 5. Setup explicit footer controls
//            Button closeButton = new Button("Close", e -> previewDialog.close());
//
//            // Explicit Download Button (wrapped in Anchor)
//            Button downloadButton = new Button("Download");
//            downloadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//            Anchor downloadAnchor = new Anchor(pdfResource, "");
//            downloadAnchor.getElement().setAttribute("download", true);
//            downloadAnchor.add(downloadButton);
//
//            // Explicit Print Button (Uses JS to open the PDF stream and trigger browser print)
//            Button printButton = new Button("Print", e -> {
//                UI.getCurrent().getPage().executeJs(
//                        "const w = window.open($0, '_blank'); w.focus(); w.print();",
//                        pdfResource
//                );
//            });
//
//            // Add actions to dialog footer
//            HorizontalLayout footerLayout = new HorizontalLayout(printButton, downloadAnchor, closeButton);
//            previewDialog.getFooter().add(footerLayout);
//
//            // 6. Show the dialog
//            previewDialog.open();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            Notification.show("Failed to generate preview: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
//                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
//        }
//    }
//}
//
//
//import com.vaadin.flow.component.UI;
//import com.vaadin.flow.component.button.Button;
//import com.vaadin.flow.component.button.ButtonVariant;
//import com.vaadin.flow.component.dialog.Dialog;
//import com.vaadin.flow.component.html.Anchor;
//import com.vaadin.flow.component.html.H2;
//import com.vaadin.flow.component.html.IFrame;
//import com.vaadin.flow.component.notification.Notification;
//import com.vaadin.flow.component.notification.NotificationVariant;
//import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
//import com.vaadin.flow.component.orderedlayout.VerticalLayout;
//import com.vaadin.flow.component.combobox.ComboBox;
//import com.vaadin.flow.router.PageTitle;
//import com.vaadin.flow.router.Route;
//import com.vaadin.flow.server.StreamResource;
//import com.vaadin.flow.server.auth.AnonymousAllowed;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.io.ByteArrayInputStream;
//import java.nio.charset.StandardCharsets;
//import java.time.LocalDate;
//import java.util.List;
//
//@Route(value = "report", layout = MainLayout.class)
//@PageTitle("Reports | APG")
//@Menu(order = 1, title = "Generate Reports")
//public class ReportView extends VerticalLayout {
//
//    private final ReportService reportService;
//    private final EmployeeRepository employeeRepository;
//
//    @Autowired
//    public ReportView(ReportService reportService, EmployeeRepository employeeRepository) {
//        this.reportService = reportService;
//        this.employeeRepository = employeeRepository;
//
//        setAlignItems(Alignment.CENTER);
//        setPadding(true);
//        setSpacing(true);
//
//        H2 title = new H2("Generate Annual Reports");
//        add(title);
//
//        ComboBox<String> yearSelector = new ComboBox<>("Payroll Year");
//        List<String> availableYears = employeeRepository.findAvailableYears();
//        if (availableYears != null && !availableYears.isEmpty()) {
//            yearSelector.setItems(availableYears);
//            yearSelector.setValue(availableYears.get(0));
//        } else {
//            String thisYear = String.valueOf(LocalDate.now().getYear());
//            yearSelector.setItems(thisYear);
//            yearSelector.setValue(thisYear);
//        }
//
//        Button previewButton = new Button("Generate Preview");
//        previewButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//        previewButton.addClickListener(e -> openPreviewDialog(yearSelector.getValue()));
//
//        add(yearSelector, previewButton);
//    }
//
//    private void openPreviewDialog(String year) {
//        if (year == null || year.isBlank()) {
//            Notification.show("Please select a year.", 3000, Notification.Position.MIDDLE)
//                    .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
//            return;
//        }
//
//        try {
//            byte[] pdfBytes = reportService.generateAnnualPayslipsPdf(year);
//            if (pdfBytes == null || pdfBytes.length == 0) {
//                Notification.show("Generated PDF is empty.", 3000, Notification.Position.MIDDLE)
//                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
//                return;
//            }
//
//            StreamResource pdfResource = new StreamResource("Annual_Payslips_" + year + ".pdf",
//                    (InputStreamFactory) () -> new ByteArrayInputStream(pdfBytes));
//            pdfResource.setContentType("application/pdf");
//
//            // Register resource and obtain a URL that the browser can load
//            StreamResourceRegistry registry = VaadinSession.getCurrent().getResourceRegistry();
//            StreamRegistration registered = registry.registerResource(pdfResource);
//            String resourceUri = registered.getResourceUri().toString();
//
//            Dialog previewDialog = new Dialog();
//            previewDialog.setHeaderTitle("Report Preview - Year: " + year);
//            previewDialog.setWidth("80vw");
//            previewDialog.setHeight("90vh");
//            previewDialog.setResizable(true);
//            previewDialog.setDraggable(true);
//            previewDialog.setModal(true);
//
//            IFrame pdfViewer = new IFrame(resourceUri);
//            pdfViewer.setSizeFull();
//            pdfViewer.getElement().setAttribute("sandbox", ""); // optional
//            previewDialog.add(pdfViewer);
//
//            // Footer controls
//            Button closeButton = new Button("Close", e -> previewDialog.close());
//
//            Button downloadButton = new Button("Download");
//            downloadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//            Anchor downloadAnchor = new Anchor(resourceUri, "");
//            downloadAnchor.getElement().setAttribute("download", "Annual_Payslips_" + year + ".pdf");
//            downloadAnchor.add(downloadButton);
//
//            Button printButton = new Button("Print");
//            printButton.addClickListener(evt -> {
//                // open the resource in a new tab and call print there
//                UI ui = UI.getCurrent();
//                if (ui != null) {
//                    ui.getPage().executeJs(
//                            "const w = window.open($0, '_blank'); if (w) { w.focus(); w.print(); }",
//                            resourceUri);
//                }
//            });
//
//            HorizontalLayout footerLayout = new HorizontalLayout(printButton, downloadAnchor, closeButton);
//            previewDialog.getFooter().add(footerLayout);
//
//            previewDialog.open();
//
//            // Optionally unregister the resource when the dialog closes to free memory
//            previewDialog.addDialogCloseActionListener(ev -> registry.unregisterResource((StreamReceiver) registered));
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//            Notification.show("Failed to generate preview: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
//                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
//        }
//    }
//}
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.StreamResourceRegistry;
import com.vaadin.flow.server.StreamRegistration;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

/**
 * Refactored ReportView with cleaner structure, fixed resource registration/unregistration,
 * proper close listener, improved sandbox attributes for PDF rendering, and safer error handling.
 * The PDF is now reliably displayed in a modal, resizable dialog using an IFrame.
 */
@Route(value = "report", layout = MainLayout.class)
@PageTitle("Reports | APG")
@Menu(order = 1, title = "Generate Reports")
@AnonymousAllowed
public class ReportView extends VerticalLayout {

    private final ReportService reportService;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public ReportView(ReportService reportService, EmployeeRepository employeeRepository) {
        this.reportService = reportService;
        this.employeeRepository = employeeRepository;

        setAlignItems(Alignment.CENTER);
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Generate Annual Reports");
        add(title);

        ComboBox<String> yearSelector = createYearSelector();
        Button previewButton = new Button("Generate Preview");
        previewButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        previewButton.addClickListener(e -> openPreviewDialog(yearSelector.getValue()));

        // Better layout for controls
        HorizontalLayout controlsLayout = new HorizontalLayout(yearSelector, previewButton);
        controlsLayout.setAlignItems(Alignment.BASELINE);
        controlsLayout.setSpacing(true);

        add(controlsLayout);
    }

    private ComboBox<String> createYearSelector() {
        ComboBox<String> yearSelector = new ComboBox<>("Payroll Year");
        yearSelector.setWidth("200px");

        List<String> availableYears = employeeRepository.findAvailableYears();

        if (availableYears != null && !availableYears.isEmpty()) {
            yearSelector.setItems(availableYears);
            yearSelector.setValue(availableYears.get(0));
        } else {
            String currentYear = String.valueOf(LocalDate.now().getYear());
            yearSelector.setItems(currentYear);
            yearSelector.setValue(currentYear);
        }

        return yearSelector;
    }
    private void openPreviewDialog(String year) {
        if (year == null || year.isBlank()) {
            Notification.show("Please select a year.", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            return;
        }

        Dialog previewDialog = new Dialog();
        previewDialog.setHeaderTitle("Report Preview - Year: " + year);
        previewDialog.setWidth("85vw");
        previewDialog.setHeight("92vh");
        previewDialog.setResizable(true);
        previewDialog.setDraggable(true);
        previewDialog.setModal(true);
        previewDialog.setCloseOnOutsideClick(true);

        StreamResourceRegistry registry = VaadinSession.getCurrent().getResourceRegistry();
        StreamRegistration registration = null;

        try {
            byte[] pdfBytes = reportService.generateAnnualPayslipsPdf(year);

            if (pdfBytes == null || pdfBytes.length == 0) {
                Notification.show("Generated PDF is empty.", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            StreamResource pdfResource = new StreamResource(
                    "Annual_Payslips_" + year + ".pdf",
                    () -> new ByteArrayInputStream(pdfBytes)
            );
            pdfResource.setContentType("application/pdf");

            // Register the resource
            registration = registry.registerResource(pdfResource);
            String resourceUri = registration.getResourceUri().toString();

            // PDF viewer
            IFrame pdfViewer = new IFrame(resourceUri);
            pdfViewer.setSizeFull();
            pdfViewer.getElement().setAttribute("sandbox", "allow-scripts allow-same-origin allow-downloads");
            previewDialog.add(pdfViewer);

            // Footer buttons
            Button closeButton = new Button("Close", e -> previewDialog.close());

            Button downloadButton = new Button("Download");
            downloadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Anchor downloadAnchor = new Anchor(resourceUri, "");
            downloadAnchor.getElement().setAttribute("download", "Annual_Payslips_" + year + ".pdf");
            downloadAnchor.add(downloadButton);

            Button printButton = new Button("Print");
            printButton.addClickListener(evt -> {
                UI ui = UI.getCurrent();
                if (ui != null) {
                    ui.getPage().executeJs(
                            "const w = window.open($0, '_blank'); if (w) { w.focus(); w.print(); }",
                            resourceUri
                    );
                }
            });

            HorizontalLayout footerLayout = new HorizontalLayout(printButton, downloadAnchor, closeButton);
            footerLayout.setSpacing(true);
            previewDialog.getFooter().add(footerLayout);

            // === FIXED CLEANUP ===
            final StreamRegistration finalRegistration = registration;
            previewDialog.addClosedListener(e -> {
                if (finalRegistration != null) {
                    finalRegistration.unregister();   // ← Correct way!
                }
            });

            previewDialog.open();

        } catch (Exception ex) {
            // Clean up in case of error
            if (registration != null) {
                registration.unregister();
            }
            ex.printStackTrace();
            Notification.show("Failed to generate preview: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
//    private void openPreviewDialog(String year) {
//        if (year == null || year.isBlank()) {
//            Notification.show("Please select a year.", 3000, Notification.Position.MIDDLE)
//                    .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
//            return;
//        }
//
//        Dialog previewDialog = new Dialog();
//        previewDialog.setHeaderTitle("Report Preview - Year: " + year);
//        previewDialog.setWidth("85vw");
//        previewDialog.setHeight("92vh");
//        previewDialog.setResizable(true);
//        previewDialog.setDraggable(true);
//        previewDialog.setModal(true);
//        previewDialog.setCloseOnOutsideClick(true);
//
//        StreamResourceRegistry registry = VaadinSession.getCurrent().getResourceRegistry();
//        StreamRegistration registration = null;
//
//        try {
//            byte[] pdfBytes = reportService.generateAnnualPayslipsPdf(year);
//
//            if (pdfBytes == null || pdfBytes.length == 0) {
//                Notification.show("Generated PDF is empty.", 3000, Notification.Position.MIDDLE)
//                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
//                return;
//            }
//
//            // Create resource (no unnecessary cast)
//            StreamResource pdfResource = new StreamResource(
//                    "Annual_Payslips_" + year + ".pdf",
//                    () -> new ByteArrayInputStream(pdfBytes)
//            );
//            pdfResource.setContentType("application/pdf");
//
//            // Register resource to get browser-accessible URL
//            registration = registry.registerResource(pdfResource);
//            String resourceUri = registration.getResourceUri().toString();
//
//            // PDF viewer in IFrame (improved sandbox for better browser PDF support)
//            IFrame pdfViewer = new IFrame(resourceUri);
//            pdfViewer.setSizeFull();
//            pdfViewer.getElement().setAttribute("sandbox", "allow-scripts allow-same-origin allow-downloads");
//
//            previewDialog.add(pdfViewer);
//
//            // Footer controls
//            Button closeButton = new Button("Close", e -> previewDialog.close());
//
//            // Download button via Anchor (standard pattern)
//            Button downloadButton = new Button("Download");
//            downloadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
//            Anchor downloadAnchor = new Anchor(resourceUri, "");
//            downloadAnchor.getElement().setAttribute("download", "Annual_Payslips_" + year + ".pdf");
//            downloadAnchor.add(downloadButton);
//
//            // Print button (opens in new tab and triggers browser print)
//            Button printButton = new Button("Print");
//            printButton.addClickListener(evt -> {
//                UI ui = UI.getCurrent();
//                if (ui != null) {
//                    ui.getPage().executeJs(
//                            "const w = window.open($0, '_blank'); if (w) { w.focus(); w.print(); }",
//                            resourceUri
//                    );
//                }
//            });
//
//            HorizontalLayout footerLayout = new HorizontalLayout(printButton, downloadAnchor, closeButton);
//            footerLayout.setSpacing(true);
//            previewDialog.getFooter().add(footerLayout);
//
//            // Clean up resource when dialog is closed (fixes original cast bug)
//            final StreamRegistration finalRegistration = registration;
//            previewDialog.addClosedListener(e -> {
//                if (finalRegistration != null) {
//                    registry.unregisterResource(finalRegistration);
//                }
//            });
//
//            previewDialog.open();
//
//        } catch (Exception ex) {
//            // Clean up any partially registered resource in case of error
//            if (registration != null) {
//                registry.unregisterResource(registration);
//            }
//            ex.printStackTrace();
//            Notification.show("Failed to generate preview: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
//                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
//        }
//    }
}