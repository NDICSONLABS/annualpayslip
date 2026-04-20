package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.entity.Employee;
import cm.ndicsonlabs.apg.service.EmployeeService;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.vaadin.crudui.crud.CrudOperation;
import org.vaadin.crudui.crud.impl.GridCrud;
import org.vaadin.crudui.form.CrudFormFactory;

// =============================================
// 2. NEW: EmployeeCrudView.java
// =============================================
@Route(value = "employees", layout = MainLayout.class)
@PageTitle("Manage Employees | APG")
@Menu(order = 2, title = "Manage Employees")   // Appears in your sidebar menu
@PermitAll                                            // Change to @RolesAllowed("ADMIN") if you want admin-only access
public class EmployeeCrudView extends VerticalLayout {

    public EmployeeCrudView(EmployeeService employeeService) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Employee Management");
        add(title);

        // ====================== CRUD UI (using the requested library) ======================
        // GridCrud is the recommended component from https://github.com/alejandro-du/crudui
        GridCrud<Employee> crud = new GridCrud<>(Employee.class);

        // Optional: nicer layout (you can use HorizontalSplitCrudLayout, VerticalSplitCrudLayout, etc.)
        // GridCrud<Employee> crud = new GridCrud<>(Employee.class, new HorizontalSplitCrudLayout());

        // Wire the backend operations (Spring Data JPA via our service)
        crud.setFindAllOperation(employeeService::findAll);
        crud.setAddOperation(employeeService::save);
        crud.setUpdateOperation(employeeService::save);
        crud.setDeleteOperation(employeeService::delete);

        // ====================== Customize the form (highly recommended) ======================
        CrudFormFactory<Employee> formFactory = crud.getCrudFormFactory();

        // Which fields are visible for each operation
        formFactory.setVisibleProperties(
                CrudOperation.READ,
                "serialNumber", "name", "category", "cnps"
        );
        formFactory.setVisibleProperties(
                CrudOperation.ADD,
                "name", "category", "cnps"
        );
        formFactory.setVisibleProperties(
                CrudOperation.UPDATE,
                "name", "category", "cnps"
        );
        formFactory.setVisibleProperties(
                CrudOperation.DELETE,
                "serialNumber", "name"
        );

        // Friendly column / field captions
        formFactory.setFieldCaptions(
                "Serial Number", "Full Name", "Category", "CNPS Number"
        );

        // Make serialNumber read-only when editing (it is the primary key)
        // The library allows per-field customization via the form factory
//        formFactory.setReadOnly("serialNumber", true);   // works on UPDATE

        // Optional: make serialNumber required on ADD
        formFactory.setFieldProvider("serialNumber", field -> {
            IntegerField tf = new IntegerField();
            tf.setRequiredIndicatorVisible(true);
            return tf;
        });

        // ====================== Customize the Grid ======================
        crud.getGrid().setColumns("serialNumber", "name", "category", "cnps");
        crud.getGrid().getColumnByKey("serialNumber").setHeader("Serial #").setFlexGrow(0).setWidth("120px");
        crud.getGrid().getColumnByKey("name").setHeader("Employee Name").setFlexGrow(2);
        crud.getGrid().getColumnByKey("category").setHeader("Category").setFlexGrow(1);
        crud.getGrid().getColumnByKey("cnps").setHeader("CNPS").setFlexGrow(1);

        // Make the whole CRUD component fill the remaining space
        crud.setSizeFull();

        add(crud);

        // Optional: refresh button (the library already has built-in refresh)
        Button refreshButton = new Button("Refresh List", e -> crud.refreshGrid());
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add(refreshButton);   // placed below the CRUD for convenience
    }
}