package cm.ndicsonlabs.apg.ui;

import cm.ndicsonlabs.apg.dto.UserDTO;
import cm.ndicsonlabs.apg.entity.Role;
import cm.ndicsonlabs.apg.entity.User;
import cm.ndicsonlabs.apg.service.UserService;
import cm.ndicsonlabs.base.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.vaadin.crudui.crud.CrudOperation;
import org.vaadin.crudui.crud.impl.GridCrud;
import org.vaadin.crudui.form.CrudFormFactory;

import java.util.stream.Collectors;

// =============================================
// 3. NEW FILE: UserCrudView.java
// =============================================
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Manage Users | APG")
@Menu(order = 3, title = "Manage Users")
@RolesAllowed("ADMIN")                    // Only admins can manage users
public class UserCrudView extends VerticalLayout {

    public UserCrudView(UserService userService) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("User Management");
        add(title);

        // GridCrud using the DTO (secure, no raw password in grid)
        GridCrud<UserDTO> crud = new GridCrud<>(UserDTO.class);

        // Wire CRUD operations with DTO mapping
        crud.setFindAllOperation(() ->
                userService.findAllUsers().stream()
                        .map(userService::toDTO)
                        .toList()
        );

        crud.setAddOperation(dto -> {
            User user = userService.fromDTO(dto, null);
            User saved = userService.save(user);
            return userService.toDTO(saved);
        });

        crud.setUpdateOperation(dto -> {
            User existing = userService.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            User updated = userService.fromDTO(dto, existing);
            User saved = userService.save(updated);
            return userService.toDTO(saved);
        });

        crud.setDeleteOperation(dto -> {
            User existing = userService.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            userService.delete(existing);
        });

        // ====================== FORM CUSTOMIZATION ======================
        CrudFormFactory<UserDTO> formFactory = crud.getCrudFormFactory();

        // Different fields per operation
        formFactory.setVisibleProperties(CrudOperation.READ,
                 "username", "enabled", "department", "roles");
        formFactory.setVisibleProperties(CrudOperation.ADD,
                "username", "password", "enabled", "department", "roles");
        formFactory.setVisibleProperties(CrudOperation.UPDATE,
                 "username", "password", "enabled", "department", "roles");
        formFactory.setVisibleProperties(CrudOperation.DELETE,
                "username");

        // Friendly captions
        formFactory.setFieldCaptions(
                "Username", "Password", "Enabled", "Department", "Roles"
        );

        // Custom field providers (critical for types & security)
//        formFactory.setFieldProvider("id", ignored -> {
//            TextField tf = new TextField("ID");
//            tf.setReadOnly(true);
//            return tf;
//        });

        formFactory.setFieldProvider("password", ignored -> {
            PasswordField pf = new PasswordField("Password");
            pf.setRevealButtonVisible(true);
            return pf;
        });

        formFactory.setFieldProvider("roles", ignored -> {
            CheckboxGroup<Role> group = new CheckboxGroup<>("Roles");
            group.setItems(Role.values());
            group.setItemLabelGenerator(Role::name);
            return group;
        });

        // Make username required on both ADD and UPDATE
        formFactory.setFieldProvider("username", ignored -> {
            TextField tf = new TextField("Username");
            tf.setRequiredIndicatorVisible(true);
            return tf;
        });

        // ====================== GRID CUSTOMIZATION ======================
        crud.getGrid().setColumns("username", "department", "enabled");

        // Custom column for roles (comma-separated)
        crud.getGrid().addColumn(dto ->
                        dto.getRoles().stream()
                                .map(Role::name)
                                .sorted()
                                .collect(Collectors.joining(", ")))
                .setHeader("Roles")
                .setAutoWidth(true)
                .setSortable(false);

        // Nice headers
//        crud.getGrid().getColumnByKey("id").setHeader("ID").setWidth("80px").setFlexGrow(0);
        crud.getGrid().getColumnByKey("username").setHeader("Username").setFlexGrow(2);
        crud.getGrid().getColumnByKey("department").setHeader("Department");
        crud.getGrid().getColumnByKey("enabled").setHeader("Enabled");

        crud.setSizeFull();

        add(crud);

        // Optional refresh button
        Button refreshButton = new Button("Refresh List", e -> crud.refreshGrid());
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        add(refreshButton);
    }
}