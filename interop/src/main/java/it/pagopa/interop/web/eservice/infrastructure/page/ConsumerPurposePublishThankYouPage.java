package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeDetailsPage;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/fruizione/finalita/${purposeId}/feedback")
public interface ConsumerPurposePublishThankYouPage extends Page {

    @XPath(".//*[@id='interop-sidenav-main']")
    Component sideNavContainer();

    Breadcrumbs breadcrumbs();

    @XPath(".//main//*[local-name()='svg' and contains(@class, 'MuiSvgIcon-root')]")
    Component checkIcon();

    @XPath(".//main//h1")
    Label title();

    @XPath(".//main//p[contains(@class, 'MuiTypography-body1')]")
    Label description();

    @XPath(".//main//button[contains(@class, 'MuiButton-contained')]")
    Button actionButton();


    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> title().exists(Gettable.FindPolicy.VISIBLE) && actionButton().exists(Gettable.FindPolicy.VISIBLE),
                loaded -> loaded,
                "ConsumerPurposePublishThankYouPage did not load within the expected time"
        );
    }
}

