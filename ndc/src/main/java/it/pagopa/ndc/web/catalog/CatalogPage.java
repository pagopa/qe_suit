package it.pagopa.ndc.web.catalog;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.ndc.web.catalog.section.AppliedFiltersSummary;
import it.pagopa.ndc.web.catalog.section.AssetStatistics;
import it.pagopa.ndc.web.catalog.section.CatalogSearchForm;
import it.pagopa.ndc.web.catalog.section.ResultsToolbar;
import it.pagopa.ndc.web.catalog.section.SearchResults;
import it.pagopa.ndc.web.catalog.section.SemanticResourceHeader;
import it.pagopa.utils.async.PollingUtils;

/**
 * Catalogue page (/catalogo/, WI-2 / NDC-105), split into its sections.
 *
 * <p>Reference: the NDC AS-IS copy of 10 November 2026 plus WI-2 of the WP_NDCCatalog implementation plan, not the
 * Figma. The new portal uses Bootstrap Italia, so every section is anchored on a heading or an ARIA attribute and the
 * selectors rely on roles, ARIA attributes and visible texts, not on CSS classes.</p>
 */
@Url("${ndc.web.base-url}/catalogo/")
public interface CatalogPage extends Page {

    String EXPECTED_TITLE = "Catalogo delle risorse semantiche";

    SemanticResourceHeader semanticResourceHeader();

    CatalogSearchForm searchForm();

    AppliedFiltersSummary appliedFilters();

    ResultsToolbar resultsToolbar();

    SearchResults searchResults();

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
