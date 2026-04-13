package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.service.ExcelProcessorService;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;

//@Route(value = "import", layout = MainLayout.class)
//@PageTitle("Import Data | APG")
//@Menu(order = 4, title = "Import Payroll Data")
//public class ImportView extends VerticalLayout {
//
//    @Autowired
//    public ImportView(ExcelProcessorService excelProcessorService) {
//        setAlignItems(Alignment.CENTER);
//
//        H2 title = new H2("Import Monthly Payroll");
//        Paragraph desc = new Paragraph("Upload the monthly DIPE Excel sheets here. Data is aggregated automatically.");
//
//        MemoryBuffer buffer = new MemoryBuffer();
//        Upload upload = new Upload(buffer);
//        upload.setAcceptedFileTypes(".xlsx", ".xls");
//
//        upload.addSucceededListener(event -> {
//            try {
//                excelProcessorService.processExcelStream(buffer.getInputStream());
//                Notification.show("Payroll imported successfully!", 4000, Notification.Position.TOP_CENTER)
//                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
//            } catch (Exception e) {
//                Notification.show("Error: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
//                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
//            }
//        });
//
//        add(title, desc, upload);
//    }
//}
//package cm.ndicson.apg.ui;
//
//import cm.ndicson.apg.service.ExcelProcessorService;
//import com.vaadin.flow.component.html.H2;
//import com.vaadin.flow.component.html.Paragraph;
//import com.vaadin.flow.component.notification.Notification;
//import com.vaadin.flow.component.notification.NotificationVariant;
//import com.vaadin.flow.component.orderedlayout.VerticalLayout;
//import com.vaadin.flow.component.upload.Upload;
//import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
//import com.vaadin.flow.router.PageTitle;
//import com.vaadin.flow.router.Route;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.io.InputStream;

@Route(value = "import", layout = MainLayout.class)
@PageTitle("Import Data | APG")
@Menu(order = 3, title = "Import Payroll Data")
public class ImportView extends VerticalLayout {

    @Autowired
    public ImportView(ExcelProcessorService excelProcessorService) {
        setAlignItems(Alignment.CENTER);

        H2 title = new H2("Import Payroll Batch");
        Paragraph desc = new Paragraph("Select multiple monthly Excel files or drag-and-drop a folder to import the entire year's data at once.");

        // MultiFileMemoryBuffer handles multiple files in one upload action
        MultiFileMemoryBuffer buffer = new MultiFileMemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".xlsx", ".xls");

        // Fired for EACH file in the batch as it finishes uploading
        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            try {
                InputStream is = buffer.getInputStream(fileName);
                excelProcessorService.processExcelStream(is);
                Notification.show(fileName + " processed successfully.", 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                e.printStackTrace();
                Notification.show("Error processing " + fileName + ": " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        // Fired when the entire batch is complete
        upload.addAllFinishedListener(event -> {
            Notification.show("Batch Upload Complete! Database updated.", 5000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_PRIMARY);
        });

        add(title, desc, upload);
    }
}