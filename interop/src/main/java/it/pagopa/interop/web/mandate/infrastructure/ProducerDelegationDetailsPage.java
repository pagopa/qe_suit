package it.pagopa.interop.web.mandate.infrastructure;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.mui.DownloadButton;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/aderente/deleghe/${delegationId}")
public interface ProducerDelegationDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//button[normalize-space()='Revoca']")
    Button revokeButton();

    @XPath(".//h2")
    Label generalInfoSectionTitle();

    @XPath(".//p[normalize-space()='Nome e-service']")
    Label eServiceLabel();

    @XPath(".//a[contains(@href,'e-service/')]")
    Link eServiceLink();

    @XPath(".//p[normalize-space()='Erogatore']")
    Label providerLabel();

    @XPath(".//p[normalize-space()='Erogatore']/ancestor::div[1]/following-sibling::div//span")
    Label providerValue();

    @XPath(".//p[normalize-space()='Tipologia']")
    Label typeLabel();

    @XPath(".//p[normalize-space()='Tipologia']/ancestor::div[1]/following-sibling::div//span")
    Label typeValue();

    @XPath(".//p[normalize-space()='Delegato']")
    Label delegateLabel();

    @XPath(".//p[normalize-space()='Delegato']/ancestor::div[1]/following-sibling::div//span")
    Label delegateValue();

    @XPath(".//p[normalize-space()='Data di richiesta']")
    Label requestDateLabel();

    @XPath(".//p[normalize-space()='Data di richiesta']/ancestor::div[1]/following-sibling::div//span")
    Label requestDateValue();

    @XPath(".//p[normalize-space()='Stato della delega']")
    Label delegationStatusLabel();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip delegationStatusChip();

    @XPath(".//button[.//span[normalize-space()='Scarica il documento di delega']]")
    DownloadButton downloadDelegationButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> breadcrumbs().getPath().equals("Profilo ente/Deleghe/Gestisci delega")
                        && pageTitle().read().equals("Gestisci delega"),
                isLoaded -> isLoaded,
                "delegationDetailsPage not loaded"
        );
    }
}
