package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

@Url("${interop.web.producer-e-service-list}/${eserviceId}/${descriptorId}/feedback")
public interface EServicePublishThankYouPage extends Page {

    @XPath(".//*[@id='interop-sidenav-main']")
    Component sideNavContainer();

    Breadcrumbs breadcrumbs();

    @XPath(".//main//*[local-name()='svg' and contains(@class, 'MuiSvgIcon-root')]")
    Component checkIcon();

    @XPath(".//main//h1")
    Label title();

    @XPath(".//main//p[contains(@class, 'MuiTypography-root')]")
    Label description();

    @XPath(".//main//ul")
    Component bulletList();

    @XPath(".//main//ul/li")
    List<Label> bulletPoints();

    @XPath(".//main//button[contains(@class, 'MuiButton-contained')]")
    Button actionButton();


    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> title().exists(Gettable.FindPolicy.VISIBLE) && actionButton().exists(Gettable.FindPolicy.VISIBLE),
                loaded -> loaded,
                "EServicePublishThankYouPage did not load within the expected time"
        );
    }
}

