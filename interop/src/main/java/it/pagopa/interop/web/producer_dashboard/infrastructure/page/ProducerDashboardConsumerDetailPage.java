package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.PageSize;
import it.pagopa.infrastructure.suit.component.mui.Pagination;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardSortingMenu;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** P9: e-services of a selected consumer. */
@Url("${interop.web.base-url}/erogazione/panoramica/fruitori/${consumerId}")
public interface ProducerDashboardConsumerDetailPage extends Page {

    String DESCRIPTION = "Vedi quali dei tuoi e-service fruisce questo ente.";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='" + DESCRIPTION + "']")
    Label description();

    @XPath(".//*[normalize-space(text())='Totale e-service fruiti']")
    Label totalEServicesLabel();

    @XPath(".//*[normalize-space(text())='Totale e-service fruiti']/following-sibling::*[1]")
    Label totalEServicesValue();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome e-service']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Nome e-service ') or"
            + " starts-with(normalize-space(.), 'Chiamate giornaliere approvate ')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultati') and not(.//*[contains(normalize-space(.), ' risultati')])]")
    Label resultsCount();

    Table eservicesTable();

    Pagination pagination();

    PageSize pageSize();

    @XPath(".//*[normalize-space(text())='Nessun e-service trovato']")
    Label emptyState();

    @XPath(".//a[starts-with(@aria-label, \"Vedi consumi previsti e finalità per l'e-service\")]")
    List<Link> eserviceDetailLinks();

    @XPath(".//*[contains(@class, 'MuiAlert-root') and contains(normalize-space(.), 'Questo ente non"
            + " fruisce di nessuno dei tuoi e-service.')]")
    Alert noRelationshipAlert();

    @XPath(".//*[normalize-space(text())='Questo ente non fruisce di nessuno dei tuoi e-service.']")
    Label noRelationshipMessage();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().exists(),
                Boolean.TRUE::equals,
                "ProducerDashboardConsumerDetailPage not loaded"
        );
    }
}
