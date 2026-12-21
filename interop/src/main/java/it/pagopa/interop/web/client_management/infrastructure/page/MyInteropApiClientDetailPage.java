package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Menu;
import it.pagopa.infrastructure.suit.component.mui.Tabs;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddPublicKeyDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAdminSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientMembersTabSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientPublicKeysTabSection;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientSetAdminDrawer;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientUpdateMetadataDrawer;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-interop/${clientId}")
public interface MyInteropApiClientDetailPage extends Page {

    String EXPECTED_BREADCRUMB_PATH = "Gestione dei client/Client Interoperabilità/Gestisci client Interoperabilità";

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label description();

    @XPath(".//button[normalize-space()=\"Simula l'ottenimento del voucher\"]")
    Button simulateVoucherButton();

    @XPath(".//button[@aria-label='Apri menù delle azioni']")
    Button actionMenuButton();

    @XPath("//ul[@role='menu']")
    Menu actionMenu();

    ClientAdminSection adminSection();

    Tabs tabs();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    ClientMembersTabSection membersTab();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    ClientPublicKeysTabSection publicKeysTab();

    ClientUpdateMetadataDrawer updateMetadataDrawer();

    ClientSetAdminDrawer setAdminDrawer();

    ClientAddMembersDrawer addMembersDrawer();

    ClientAddPublicKeyDrawer addPublicKeyDrawer();

    ClientDeleteConfirmationDialog deleteConfirmationDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> EXPECTED_BREADCRUMB_PATH.equals(breadcrumbs().getPath())
                        && title().exists(FindPolicy.VISIBLE)
                        && !title().read().isBlank(),
                Boolean::booleanValue,
                "MyInteropApiClientDetailPage not loaded"
        );
    }
}
