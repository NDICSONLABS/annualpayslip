package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.entity.CompanySettings;
import cm.ndicsonlabs.apg.repository.CompanySettingsRepository;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "settings", layout = MainLayout.class)
@PageTitle("Settings | APG")
@Menu(order = 2, title = "Company Settings")
@RolesAllowed("ADMIN")
public class SettingsView extends VerticalLayout {

    private final CompanySettingsRepository repository;
    private CompanySettings settings;

    private final TextField companyName = new TextField("Company Name");
    private final TextField employerCnps = new TextField("Employer CNPS No.");
    private final TextField employerTaxNo = new TextField("Employer Tax No.");
    private final TextField referencePrefix = new TextField("Report Reference Prefix");

    @Autowired
    public SettingsView(CompanySettingsRepository repository) {
        this.repository = repository;
        this.settings = repository.findById(1L).orElse(new CompanySettings());

        H2 title = new H2("Company Configuration");

        FormLayout form = new FormLayout();
        form.add(companyName, employerCnps, employerTaxNo, referencePrefix);

        // Bind existing data
        companyName.setValue(settings.getCompanyName() != null ? settings.getCompanyName() : "");
        employerCnps.setValue(settings.getEmployerCnps() != null ? settings.getEmployerCnps() : "");
        employerTaxNo.setValue(settings.getEmployerTaxNo() != null ? settings.getEmployerTaxNo() : "");
        referencePrefix.setValue(settings.getReferencePrefix() != null ? settings.getReferencePrefix() : "APG-REF");

        Button saveButton = new Button("Save Settings", e -> saveSettings());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(title, form, saveButton);
    }

    private void saveSettings() {
        settings.setId(1L);
        settings.setCompanyName(companyName.getValue());
        settings.setEmployerCnps(employerCnps.getValue());
        settings.setEmployerTaxNo(employerTaxNo.getValue());
        settings.setReferencePrefix(referencePrefix.getValue());

        repository.save(settings);
        Notification.show("Settings Saved Successfully", 3000, Notification.Position.TOP_CENTER);
    }
}