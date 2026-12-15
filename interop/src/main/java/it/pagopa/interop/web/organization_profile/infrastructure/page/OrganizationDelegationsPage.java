package it.pagopa.interop.web.organization_profile.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Tabs;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;


@Url("${interop.web.base-url}/aderente/deleghe")
public interface OrganizationDelegationsPage extends Page {

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//div[@role='tablist']")
    Tabs delegationTabs();

    @Override
    default void assertLoaded() {
        SoftAssertions.assertSoftly(softly -> {
            pageTitle().readAndAssert(eServiceName -> Assertions.assertThat(eServiceName).as("Page title is not blank").isNotBlank());
        });
    }
}
