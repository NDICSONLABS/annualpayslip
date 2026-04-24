package cm.ndicsonlabs.apg.ui;


import cm.ndicsonlabs.apg.common.BackupFileType;
import cm.ndicsonlabs.apg.service.BackupRestoreService;
import cm.ndicsonlabs.apg.ui.components.ProgressDialog;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static cm.ndicsonlabs.apg.common.Helpers.isSql;

@Route(value = "backup-restore", layout = MainLayout.class)
@PageTitle("Backup & Restore | APG")
@Menu(order = 4, title = "Backup & Restore")
@RolesAllowed({"ADMIN"})
public class BackupRestoreView extends VerticalLayout {
    boolean visible = false;
    private final BackupRestoreService backupRestoreService;

    @Autowired
    public BackupRestoreView(BackupRestoreService backupRestoreService) {
        this.backupRestoreService = backupRestoreService;

        setAlignItems(Alignment.CENTER);

        H2 title = new H2("Database Backup & Restore");
        Paragraph desc = new Paragraph("Manage your database state. You can export the current schema and data as an SQL file, or restore the database from a previously generated backup.");

        // Section containers
        VerticalLayout backupSection = createBackupSection();
        VerticalLayout restoreSection = createRestoreSection();

        // Layout styling
        backupSection.setAlignItems(Alignment.CENTER);
        restoreSection.setAlignItems(Alignment.CENTER);
        backupSection.getStyle().set("padding", "2rem").set("border", "1px solid var(--lumo-contrast-10pct)").set("border-radius", "8px").set("width", "100%").set("max-width", "600px");
        restoreSection.getStyle().set("padding", "2rem").set("border", "1px solid var(--lumo-contrast-10pct)").set("border-radius", "8px").set("width", "100%").set("max-width", "600px").set("margin-top", "1rem");

        add(title, desc, backupSection, restoreSection);
    }

    private VerticalLayout createBackupSection() {
        VerticalLayout layout = new VerticalLayout();
        H3 heading = new H3("Export Backup");
        Paragraph info = new Paragraph("Generate and download a .sql dump of the current database.");

        Button generateBtn = new Button("Generate Backup File");
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        // This anchor remains hidden until the file is ready to download

        Anchor downloadAnchor = new Anchor();
        downloadAnchor.getElement().setAttribute("download", true);
        Button downloadBtn = new Button("Download Backup");
        downloadBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        downloadAnchor.add(downloadBtn);
        downloadAnchor.setVisible(visible);

        ComboBox<BackupFileType> fileType = new ComboBox<BackupFileType>("Select fileType:");
        fileType.setItems(BackupFileType.values());
        fileType.setValue(BackupFileType.SQL);

        HorizontalLayout buttonLayout = new HorizontalLayout(fileType, generateBtn, downloadAnchor);
        fileType.addValueChangeListener(e -> visible = false);
        buttonLayout.setAlignItems(Alignment.CENTER);

        generateBtn.addClickListener(e -> {
            visible = !visible;
            try {
                String ext = null;
                if (fileType.getValue() == (BackupFileType.SQL)){
                    ext = ".sql";
                }else {
                    ext = ".sql.gz";
                }

                Path tempFile = Files.createTempFile("apg_db_backup_", ext);

                backupRestoreService.createBackup(tempFile);

//                backupRestoreService.doBackup(tempFile);
//                backupRestoreService.backup(tempFile);

                String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.now());
                String fileName = "apg_backup_" + timestamp + ext;

                StreamResource streamResource = new StreamResource(fileName, () -> {
                    try {
                        return new FileInputStream(tempFile.toFile());
                    } catch (IOException ex) {
                        Notification.show("Error reading backup file.", 3000, Notification.Position.MIDDLE);
                        return null;
                    }
                });

                downloadAnchor.setHref(streamResource);
                downloadAnchor.setVisible(visible);
                generateBtn.setText("Regenerate Backup");

                Notification.show("Backup generated successfully! Click download.", 5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            } catch (Exception ex) {
                ex.printStackTrace();
                Notification.show("Error generating backup: " + ex.getMessage(), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        layout.add(heading, info, buttonLayout);
        return layout;
    }

    private VerticalLayout createRestoreSection() {
        VerticalLayout layout = new VerticalLayout();
        H3 heading = new H3("Restore Database");
        Paragraph info = new Paragraph("Upload a .sql backup file to execute against the database. Warning: This will modify your current data.");
        info.getStyle().set("color", "var(--lumo-error-text-color)");


        // MemoryBuffer for a single file since we only restore one SQL dump at a time
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".gz", ".sql");
        upload.setMaxFiles(1);


        upload.addSucceededListener(event -> {
            String fileName = event.getFileName();
            System.out.println("File name "+fileName);

            ProgressDialog progress = new ProgressDialog("Restoring Database");
            progress.open();
//            handleRestoreWithoutBS(buffer, fileName);
            if (isSql(Path.of(fileName))) {
                handleRestoreWithoutBgSrv(buffer, fileName, progress);
            } else {
                handleRestore(buffer, progress);
            }
            upload.clearFileList(); // Reset upload components

        });

        layout.add(heading, info, upload);
        return layout;
    }

    private void handleRestoreWithoutBgSrv(MemoryBuffer buffer, String fileName, ProgressDialog progressDialog) {
        Path tempSqlFile = null;
        try {
            // The service requires a Path, so we write the MemoryBuffer stream to a temporary file
            progressDialog.updateStatus("Writing memory buffer stream to a temporary file...");
            tempSqlFile = Files.createTempFile("apg_db_restore_", ".sql");
            try (InputStream is = buffer.getInputStream()) {
                Files.copy(is, tempSqlFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // Execute restore
            progressDialog.updateStatus("Executing database restoration script...");
            backupRestoreService.doBackupRestore(tempSqlFile);

            progressDialog.updateStatus("Done!!!");
            Notification.show(fileName + " restored successfully.", 10000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (Exception e) {
            e.printStackTrace();
            progressDialog.updateStatus("Error restoring " + fileName);
            Notification.show("Error restoring " + fileName + ": " + e.getMessage(), 7000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            // Cleanup temp file
            progressDialog.close();
            if (tempSqlFile != null) {
                try {
                    Files.deleteIfExists(tempSqlFile);
                } catch (IOException ignored) {}
            }
        }
    }

    private void handleRestore(MemoryBuffer buffer, ProgressDialog progress) {

        UI ui = UI.getCurrent();
        Thread restoreThread = new Thread(() -> {
            Path tempFile = null;
            try {
                ui.access(() -> {
                progress.updateStatus("Saving uploaded file...");});
                tempFile = Files.createTempFile("restore_", ".sql.gz");
                Files.copy(buffer.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);


                ui.access(() -> {progress.updateStatus("Executing restore (this may take a moment)...");});
                backupRestoreService.doBackupRestore(tempFile);

                ui.access(() -> {
                    progress.updateStatus("Database restored!");
                    Notification.show("Restore Complete!", 3000, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                });

            } catch (Exception ex) {
                ui.access(() -> {
                    progress.updateStatus("Error occur!");
                    Notification.show("Critical Error: " + ex.getMessage(), 10000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                });
            } finally {
                final Path toDelete = tempFile;
                ui.access(() -> {
                    progress.close();
                    try {
                        if (toDelete != null) Files.deleteIfExists(toDelete);
                    } catch (Exception ignored) {
                    }
                });
            }
        });

        restoreThread.start();
    }
}