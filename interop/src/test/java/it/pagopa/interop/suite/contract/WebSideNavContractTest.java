package it.pagopa.interop.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.infrastructure.config.suit.component.SideNav;
import it.pagopa.interop.web.infrastructure.config.suit.component.SideNavItem;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebSideNavContractTest {

    private final WebBrowserContractValidator webContractValidator;

    private static final int EXPECTED_SECTION_SEPARATORS = 3;

    // Top-level entry -> nested entries, in rendered order. Sections are separated by horizontal lines:
    // | [Catalogo e-service, Notifiche] | [Fruizione ... Strumenti per lo sviluppo] | [Utenti, Gruppi]
    private static final Map<String, List<String>> ADMIN_MENU = adminMenu();

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> sideNavMustShowExpectedEntriesForAdmin() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Side navigation for ADMIN shows the expected sections, entries and hierarchy",
                                page -> {
                                },
                                page -> {
                                    SideNav sideNav = page.sideNav();
                                    sideNav.assertLoaded();
                                    Assertions.assertThat(sideNav.dividers())
                                            .as("Menu sections must be separated by horizontal lines")
                                            .hasSize(EXPECTED_SECTION_SEPARATORS);
                                    Assertions.assertThat(readMenu(sideNav))
                                            .as("Side navigation entries and hierarchy must be correct")
                                            .containsExactlyEntriesOf(ADMIN_MENU);
                                    Assertions.assertThat(sideNav.notificationsBadge().exists(Gettable.FindPolicy.PRESENT))
                                            .as("Notifications entry must show a badge").isTrue();
                                }
                        )
                ));
    }

    // The menu is an accordion and nested entries sit outside the group's own item, so each group
    // is opened, read and closed in turn. Leaf entries are never clicked because they navigate away.
    private static Map<String, List<String>> readMenu(SideNav sideNav) {
        Map<String, List<String>> menu = new LinkedHashMap<>();
        for (SideNavItem item : sideNav.items()) {
            String text = item.text();
            if (!item.isGroup()) {
                menu.put(text, List.of());
                continue;
            }
            item.expand();
            menu.put(text, sideNav.expandedEntries().stream().map(SideNavItem::text).toList());
            item.collapse();
        }
        return menu;
    }

    //Map definition with the expected structure of the admin menu

    private static Map<String, List<String>> adminMenu() {
        boolean dashboardEnabled = Boolean.getBoolean(
                "qa.producer-dashboard.expected-enabled"
        );

        Map<String, List<String>> menu = new LinkedHashMap<>();

        menu.put("Catalogo e-service", List.of());
        menu.put("Notifiche", List.of());

        menu.put("Fruizione", List.of(
                "Richieste inviate",
                "Finalità inviate",
                "Tutti i template finalità",
                "I miei template finalità"
        ));

        List<String> providerMenu = new ArrayList<>();

        if (dashboardEnabled) {
            providerMenu.add("Panoramica");
        }

        providerMenu.addAll(List.of(
                "Panoramica",
                "I miei e-service",
                "Richieste ricevute",
                "Finalità ricevute",
                "Tutti i template e-service",
                "I miei template e-service",
                "Portachiavi erogatore"
        ));

        menu.put("Erogazione", List.copyOf(providerMenu));

        menu.put("Gestione dei client", List.of(
                "Client e-service",
                "Client interoperabilità"
        ));

        menu.put("Profilo ente", List.of(
                "Informazioni e attributi",
                "Gestione attributi",
                "Deleghe"
        ));

        menu.put("Strumenti per lo sviluppo", List.of());
        menu.put("Utenti", List.of());
        menu.put("Gruppi", List.of());

        return menu;
    }

}
