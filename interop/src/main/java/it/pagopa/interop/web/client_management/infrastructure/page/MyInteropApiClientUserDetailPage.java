package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.client_management.infrastructure.page.component.OperatorActionDialog;
import it.pagopa.interop.web.client_management.infrastructure.page.component.OperatorGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-interop/${clientId}/operatori/${userId}")
public interface MyInteropApiClientUserDetailPage extends Page {

    String EXPECTED_BREADCRUMB_PATH =
            "Gestione dei client/Client Interoperabilità/Gestisci client Interoperabilità/Gestisci utente";

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//div[@data-testid='page-container-header-actions']//button[normalize-space()='Rimuovi dal client']")
    Button removeFromClientButton();

    @XPath(".//div[@data-testid='page-container-header-actions']//button[normalize-space()='Elimina']")
    Button deleteButton();

    OperatorGeneralInfoSection generalInfoSection();

    OperatorActionDialog actionDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    if (!EXPECTED_BREADCRUMB_PATH.equals(breadcrumbs().getPath())) {
                        return false;
                    }
                    if (!title().exists(FindPolicy.VISIBLE)) {
                        return false;
                    }
                    String pageTitle = title().read();
                    return pageTitle != null && !pageTitle.isBlank();
                },
                Boolean::booleanValue,
                "My Interop Api Client User detail page did not load within the expected time"
        );
    }
}
