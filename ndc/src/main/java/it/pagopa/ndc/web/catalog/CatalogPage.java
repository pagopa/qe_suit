package it.pagopa.ndc.web.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.ndc.web.infrastructure.suit.component.Footer;
import it.pagopa.ndc.web.infrastructure.suit.component.Header;
import it.pagopa.utils.async.PollingUtils;

@Url("${ndc.web.base-url}/catalogo/")
public interface CatalogPage extends Page {

    @XPath("//header")
    Header header();

    @XPath(".//h1")
    Label pageTitle();

    @XPath("//div[contains(concat(' ', normalize-space(@class), ' '), ' ist-container ')][.//div[@id='menu-esplora'] and .//div[@id='menu-risorse'] and .//div[@id='menu-aiuto']]")
    Footer footer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Catalog page did not load within the expected time"
        );
    }
}
