package cm.ndicsonlabs.apg.ui.components;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;

public class ProgressDialog extends Dialog {

    private final ProgressBar progressBar = new ProgressBar();
    private final Text statusText = new Text("Processing...");

    public ProgressDialog(String title) {
        // Prevent user from closing the dialog manually
        setCloseOnEsc(false);
        setCloseOnOutsideClick(false);
        setModal(true);

        H3 header = new H3(title);
        progressBar.setIndeterminate(true);
        progressBar.setWidthFull();

        Div statusWrapper = new Div(statusText);
        statusWrapper.getStyle().set("margin-top", "var(--lumo-space-m)");
        statusWrapper.getStyle().set("font-style", "italic");

        VerticalLayout layout = new VerticalLayout(header, progressBar, statusWrapper);
        layout.setPadding(true);
        layout.setSpacing(true);
        layout.setAlignItems(VerticalLayout.Alignment.CENTER);
        layout.setWidth("400px");

        add(layout);
    }

    /**
     * Updates the status text from a background thread safely.
     */
    public void updateStatus(String message) {
        getUI().ifPresent(ui -> ui.access(() -> statusText.setText(message)));
    }
}