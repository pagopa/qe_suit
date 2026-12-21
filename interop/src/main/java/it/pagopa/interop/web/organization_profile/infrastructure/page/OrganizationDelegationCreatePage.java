package it.pagopa.interop.web.organization_profile.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.DelegationCreateFirstStep;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.DelegationCreateSecondStep;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/aderente/deleghe/crea")
public interface OrganizationDelegationCreatePage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @XPath(".//h1")
    Label pageTitle();

    @XPath("//button[normalize-space()='Prosegui']")
    Button continueButton();

    @XPath("//section[.//h2[normalize-space()='Tipologie di delega']]")
    DelegationCreateFirstStep firstStep();

    @XPath("//section[.//h2[contains(normalize-space(), 'Delega all') and contains(normalize-space(), 'erogazione')]]")
    DelegationCreateSecondStep secondStep();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Organization delegation create page did not load within the expected time"
        );
    }
}
