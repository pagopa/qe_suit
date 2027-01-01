package it.pagopa.interop.web.attribute.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.Assertions;


@Url("${interop.web.base-url}/aderente/certificatore")
public interface CertifyingTenantPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//div[@role='tablist']")
    Tabs attributeTabs();

    @XPath(".//table[@aria-label='Attributi assegnati']")
    Table assignedAttributesTable();

    @XPath(".//div[@data-testid='items-per-page-select']//div[contains(@class,'MuiInputBase-root')]")
    Dropdown resultsPerPageSelector();

    @XPath(".//nav[contains(@class,'MuiPagination-root')]")
    Pagination pagination();

    @Override
    default void assertLoaded() {
        pageTitle().readAndAssert(tenantName -> Assertions.assertThat(tenantName).as("Page title is not blank").isNotBlank());
    }
}
