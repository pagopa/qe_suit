package it.pagopa.interop.web.attribute.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.Assertions;

import java.util.List;


@Url("${interop.web.base-url}/aderente/anagrafica")
public interface TenantDataAndAttributesPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//h3[.='Attributi Certificati']/ancestor::section//li//*[contains(@class,'MuiCard-root')]")
    List<CertifiedAttributeItem> certifiedAttributeItems();

    interface CertifiedAttributeItem extends Card {
        @XPath(".//p[contains(@class,'MuiTypography-body1')]")
        Label name();

        @XPath(".//*[.='Attributo esteso']")
        Label extendedAttributeBadge();

        @XPath(".//*[@data-testid='InfoOutlinedIcon']")
        Chip extendedAttributeInfoIcon();
    }

    @Override
    default void assertLoaded() {
        pageTitle().readAndAssert(tenantName -> Assertions.assertThat(tenantName).as("Page title is not blank").isNotBlank());
    }
}
