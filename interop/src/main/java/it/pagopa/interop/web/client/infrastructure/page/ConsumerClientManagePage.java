package it.pagopa.interop.web.client.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Menu;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.client.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.client.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.client.infrastructure.page.component.ClientMembersTabSection;
import it.pagopa.interop.web.client.infrastructure.page.component.ClientPublicKeysTabSection;
import it.pagopa.interop.web.client.infrastructure.page.component.ClientUpdateMetadataDrawer;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-e-service/${clientId}")
public interface ConsumerClientManagePage extends Page {

    String EXPECTED_BREADCRUMB_PATH = "Gestione dei client/Client e-service/Gestisci client e-service";

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/ancestor::div[contains(@class, 'MuiStack-root')][1]/following-sibling::p[contains(@class, 'MuiTypography-body1')]")
    Label pageDescription();

    @XPath(".//button[normalize-space()=\"Simula l'ottenimento del voucher\"]")
    Button simulateVoucherButton();

    @XPath(".//button[@aria-label='Apri menù delle azioni']")
    Button actionMenuButton();

    @XPath("//ul[@role='menu']")
    Menu actionMenu();

    Tabs tabs();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    ClientMembersTabSection membersTab();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    ClientPublicKeysTabSection publicKeysTab();

    ClientUpdateMetadataDrawer updateMetadataDrawer();

    ClientAddMembersDrawer addMembersDrawer();

    ClientDeleteConfirmationDialog deleteConfirmationDialog();

    @XPath("//div[contains(@class, 'MuiDrawer-root') and .//h6[normalize-space()='Inserisci nuova chiave pubblica']]")
    Label addPublicKeyDrawer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> EXPECTED_BREADCRUMB_PATH.equals(breadcrumbs().getPath())
                        && pageTitle().exists(FindPolicy.VISIBLE)
                        && !pageTitle().read().isBlank(),
                Boolean::booleanValue,
                "ConsumerClientManagePage not loaded"
        );
    }
}
