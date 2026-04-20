package cm.ndicsonlabs.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Layout
@PermitAll
public final class MainLayout extends AppLayout {

    private static final Map<String, VaadinIcon> DEFAULT_ICON_MAP = createDefaultIconMap();
    private final AuthenticationContext authenticationContext;

    public MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;

        setPrimarySection(Section.DRAWER);
        addToNavbar(createNavbar());
        addToDrawer(createDrawer());
        getStyle().set("padding", "var(--vaadin-gap-s)");
    }

    private static VaadinIcon guessIconForTitle(String title) {
        if (title == null || title.isBlank()) {
            return VaadinIcon.FILE;
        }
        String key = title.toLowerCase(Locale.ROOT).trim();
        // try direct map match for keywords in title
        for (Map.Entry<String, VaadinIcon> e : DEFAULT_ICON_MAP.entrySet()) {
            if (key.contains(e.getKey())) {
                return e.getValue();
            }
        }
        // fallback
        return VaadinIcon.FILE;
    }

    private static Map<String, VaadinIcon> createDefaultIconMap() {
        Map<String, VaadinIcon> m = new HashMap<>();
        m.put("dashboard", VaadinIcon.DASHBOARD);
        m.put("home", VaadinIcon.HOME);
        m.put("report", VaadinIcon.TABLE);
        m.put("reports", VaadinIcon.TABLE);
        m.put("import", VaadinIcon.DOWNLOAD);
        m.put("upload", VaadinIcon.UPLOAD);
        m.put("settings", VaadinIcon.COG);
        m.put("config", VaadinIcon.COG);
        m.put("user", VaadinIcon.USER);
        m.put("users", VaadinIcon.USERS);
        m.put("people", VaadinIcon.USERS);
        m.put("payroll", VaadinIcon.COINS);
        m.put("finance", VaadinIcon.EURO);
        m.put("billing", VaadinIcon.CREDIT_CARD);
        m.put("logout", VaadinIcon.SIGN_OUT);
        m.put("help", VaadinIcon.QUESTION_CIRCLE_O);
        m.put("search", VaadinIcon.SEARCH);
        m.put("settings", VaadinIcon.COG);
        m.put("task", VaadinIcon.TASKS);
        m.put("calendar", VaadinIcon.CALENDAR);
        m.put("file", VaadinIcon.FILE);
        return m;
    }

    private Component createNavbar() {
        var appLogo = VaadinIcon.CUBES.create();
        appLogo.setSize("28px");
        appLogo.setColor("green");

        H1 title = new H1("APG Application");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), appLogo, title);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        return header;
    }

    private Component createDrawer() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(false);
        container.setSpacing(false);
        container.setSizeFull();

        var bigLogo = VaadinIcon.CUBES.create();
        bigLogo.setSize("48px");
        bigLogo.setColor("green");

        var appName = new Span("Annual Payslip Generator");
        appName.getStyle().setFontWeight(Style.FontWeight.BOLD);

        VerticalLayout brand = new VerticalLayout(bigLogo, appName);
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setPadding(true);
        brand.setSpacing(false);

        SideNav sideNav = new SideNav();
        sideNav.getStyle().set("margin", "var(--vaadin-gap-s)");

        MenuConfiguration.getMenuEntries().forEach(entry -> sideNav.addItem(createSideNavItem(entry)));

        Scroller scroller = new Scroller(sideNav);
        scroller.setSizeFull();

        HorizontalLayout logoutLayout = new HorizontalLayout();
        logoutLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        logoutLayout.getStyle().set("margin", "var(--vaadin-gap-s)");

        Button logOutBtn = new Button("Log Out", VaadinIcon.SIGN_OUT.create(), buttonClickEvent -> {
            authenticationContext.logout();
        });

        logoutLayout.add(logOutBtn);

        container.add(brand, scroller, logoutLayout);
        container.expand(scroller);
        return container;
    }

    //    private SideNavItem createSideNavItem(MenuEntry menuEntry) {
//        VaadinIcon iconKey = menuEntry.icon();
//        Icon icon;
//        if (iconKey != null) {
//            icon = new Icon(iconKey);
//        } else {
//            icon = new Icon(guessIconForTitle(menuEntry.title()));
//        }
//        return new SideNavItem(menuEntry.title(), menuEntry.path(), icon);
//    }
    private SideNavItem createSideNavItem(MenuEntry menuEntry) {
        String iconName = menuEntry.icon(); // returns String or null
        Icon icon;
        if (iconName != null && !iconName.isBlank()) {
            try {
                VaadinIcon vi = VaadinIcon.valueOf(iconName.toUpperCase(Locale.ROOT));
                icon = vi.create();
            } catch (IllegalArgumentException e) {
                // unknown name: try using the iconName as an element (e.g., "vaadin:...") or fallback
                icon = new Icon(VaadinIcon.FILE);
            }
        } else {
            icon = new Icon(guessIconForTitle(menuEntry.title()));
        }
        return new SideNavItem(menuEntry.title(), menuEntry.path(), icon);
    }
}
