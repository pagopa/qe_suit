package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.PageSize;
import it.pagopa.infrastructure.suit.component.mui.Pagination;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardSortingMenu;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.SaturationIndicator;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** P10: complete saturation list. PA-3 remains open; the locator does not fix a percentage. */
@Url("${interop.web.base-url}/erogazione/panoramica/tasso-di-saturazione")
public interface ProducerSaturationRatePage extends Page {

    String TITLE = "Consumi previsti della soglia totale per e-service";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='Vedi le versioni dei tuoi e-service ordinate per i consumi previsti della soglia totale di chiamate API.']")
    Label description();

    @XPath(".//*[normalize-space(text())='Versioni di e-service sopra la soglia totale']")
    Label overThresholdLabel();

    @XPath(".//*[normalize-space(text())='Versioni di e-service sopra la soglia totale']/parent::*/following-sibling::*[1]")
    Label overThresholdValue();

    @XPath(".//*[starts-with(normalize-space(text()), 'Versioni di e-service vicin')]")
    Label nearThresholdLabel();

    @XPath(".//*[starts-with(normalize-space(text()), 'Versioni di e-service vicin')]/parent::*/following-sibling::*[1]")
    Label nearThresholdValue();

    @XPath(".//*[normalize-space(text())='Totale versioni di e-service']")
    Label totalVersionsLabel();

    @XPath(".//*[normalize-space(text())='Totale versioni di e-service']/parent::*/following-sibling::*[1]")
    Label totalVersionsValue();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome e-service']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Percentuale ') or starts-with(normalize-space(.),"
            + " 'Nome e-service ')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultati') and not(.//*[contains(normalize-space(.), ' risultati')])]")
    Label resultsCount();

    Table eservicesTable();

    Pagination pagination();

    PageSize pageSize();

    @XPath(".//*[normalize-space(text())='Non ci sono risultati per questa ricerca']")
    Label emptyState();

    @XPath(".//button[@aria-label=\"Vai all'e-service\"]")
    List<Button> eserviceDetailButtons();

    @XPath(".//table//td[contains(normalize-space(.), '%')]")
    List<Label> saturationPercentages();

    @XPath(".//table//td[.//*[contains(normalize-space(text()), '%')]]")
    List<SaturationIndicator> saturationIndicators();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().exists(),
                Boolean.TRUE::equals,
                "ProducerSaturationRatePage not loaded"
        );
    }
}
