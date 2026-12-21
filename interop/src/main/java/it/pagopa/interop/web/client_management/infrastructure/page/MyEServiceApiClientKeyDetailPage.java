package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientDeleteConfirmationDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientKeyGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-e-service/${clientId}/chiavi/${keyId}")
public interface MyEServiceApiClientKeyDetailPage extends Page {

    String EXPECTED_BREADCRUMB_PATH =
            "Gestione dei client/Client e-service/Gestisci client e-service/Gestisci chiave";

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//button[normalize-space()='Scarica']")
    Button downloadButton();

    @XPath(".//button[normalize-space()='Elimina']")
    Button deleteButton();

    ClientKeyGeneralInfoSection generalInfoSection();

    ClientDeleteConfirmationDialog deleteConfirmationDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> breadcrumbs().exists(FindPolicy.VISIBLE)
                        && EXPECTED_BREADCRUMB_PATH.equals(breadcrumbs().getPath())
                        && title().exists(FindPolicy.VISIBLE)
                        && !title().read().isBlank()
                        && generalInfoSection().heading().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "My E-service API Client Key detail page did not load within the expected time"
        );
    }
}
