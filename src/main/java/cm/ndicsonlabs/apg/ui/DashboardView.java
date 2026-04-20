package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.repository.EmployeeRepository;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@PermitAll
@Route(value = "", layout = MainLayout.class) // Maps to Root
@PageTitle("Dashboard | APG")
@Menu(order = 0, title = "Dashboard Summary")
public class DashboardView extends VerticalLayout {


    @Autowired
    public DashboardView(EmployeeRepository employeeRepository) {
        setAlignItems(Alignment.CENTER);

        H2 title = new H2("Welcome to APG Enterprise");

        // Fetch Metrics
        long totalEmployees = employeeRepository.countTotalEmployees();
        List<String> availableYears = employeeRepository.findAvailableYears();
        int yearsTracked = availableYears.size();

        // Create Dashboard Cards
        HorizontalLayout metricsLayout = new HorizontalLayout();
        metricsLayout.setWidthFull();
        metricsLayout.setJustifyContentMode(JustifyContentMode.CENTER);

        metricsLayout.add(createCard("Total Registered Employees", String.valueOf(totalEmployees)));
        metricsLayout.add(createCard("Payroll Years Tracked", String.valueOf(yearsTracked)));
        metricsLayout.add(createCard("Latest Data Year", yearsTracked > 0 ? availableYears.get(0) : "N/A"));

        add(title, metricsLayout);

    }

    private VerticalLayout createCard(String label, String value) {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames("bg-base", "border", "border-contrast-10", "rounded-m", "p-l", "shadow-xs");
        card.setAlignItems(Alignment.CENTER);
        card.setWidth("250px");

        Span titleSpan = new Span(label);
        titleSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");

        H3 valueSpan = new H3(value);
        valueSpan.getStyle().set("margin-top", "0.5em");

        card.add(titleSpan, valueSpan);
        return card;
    }
}
