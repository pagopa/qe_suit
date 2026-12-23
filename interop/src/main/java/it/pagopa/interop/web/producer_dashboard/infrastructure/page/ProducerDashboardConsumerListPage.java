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
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** P11: consumer list. */
@Url("${interop.web.base-url}/erogazione/panoramica/fruitori")
public interface ProducerDashboardConsumerListPage extends Page {

    String TITLE = "Fruitori dei tuoi e-service";

    String DESCRIPTION = "Vedi tutti i fruitori dei tuoi e-service, di quanti e-service fruiscono e quante finalità hanno creato.";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='" + DESCRIPTION + "']")
    Label description();

    @XPath(".//*[normalize-space(text())='Totale fruitori dei tuoi e-service']")
    Label totalConsumersLabel();
    
    @XPath(".//*[normalize-space(text())='Totale fruitori dei tuoi e-service']/following-sibling::*[1]")
    Label totalConsumersValue();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome fruitore']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Nome fruitore ') or starts-with(normalize-space(.),"
            + " 'E-service fruiti ')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultati') and not(.//*[contains(normalize-space(.), ' risultati')])]")
    Label resultsCount();

    Table consumersTable();

    Pagination pagination();

    PageSize pageSize();

    @XPath(".//*[normalize-space(text())='Nessun fruitore trovato']")
    Label emptyState();

    @XPath(".//button[starts-with(@aria-label, 'Vai al dettaglio di ')]")
    List<Button> consumerDetailButtons();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().exists(),
                Boolean.TRUE::equals,
                "ProducerDashboardConsumerListPage not loaded"
        );
    }
}
