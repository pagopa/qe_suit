package it.pagopa.ndc.web.catalog.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.ndc.web.catalog.infrastructure.page.component.AssetStatistics;
import it.pagopa.ndc.web.catalog.infrastructure.page.component.SearchResultsSection;
import it.pagopa.ndc.web.catalog.infrastructure.page.component.SemanticResourceHeader;
import it.pagopa.ndc.web.infrastructure.suit.component.Header;
import it.pagopa.utils.async.PollingUtils;

/**
 * Catalogue page (/catalogo/, WI-2 / NDC-105): the common header and three sections, the page header with the total,
 * the search with its results, and the statistics by type.
 *
 * <p>Reference: the NDC AS-IS copy of 10 November 2026 plus WI-2 of the WP_NDCCatalog implementation plan, not the
 * Figma. Each section is anchored on a heading or an ARIA attribute, so it does not depend on the page markup.</p>
 */
@Url("${ndc.web.base-url}/catalogo/")
public interface CatalogPage extends Page {

    String EXPECTED_TITLE = "Catalogo delle risorse semantiche";

    @XPath("//header")
    Header header();

    SemanticResourceHeader semanticResourceHeader();

    SearchResultsSection searchResultsSection();

    AssetStatistics assetStatistics();

    /** Tooltip opened by a card's "+N" button, with the other categories (WI-2). Bootstrap renders it at body level. */
    @XPath(".//*[@role='tooltip'][normalize-space()]")
    Label categoriesTooltip();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> semanticResourceHeader().pageTitle().read(),
                EXPECTED_TITLE::equals,
                "NDC catalogue page is not loaded yet"
        );
    }
}
