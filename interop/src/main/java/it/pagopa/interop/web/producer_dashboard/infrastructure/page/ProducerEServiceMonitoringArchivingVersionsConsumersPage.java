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
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.VersionSelectorDrawer;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** D10: consumers of an archiving version. */
@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}/monitoraggio/versioni-in-archiviazione")
public interface ProducerEServiceMonitoringArchivingVersionsConsumersPage extends Page {

    String TITLE = "Fruitori di questa versione";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='Vedi quali fruitori ci sono in questa versione in fase di archiviazione.']")
    Label description();

    @XPath(".//*[normalize-space(text())='Versione']")
    Label versionLabel();

    @XPath(".//dl//*[normalize-space(text())='Versione']/parent::*/following-sibling::*[1]")
    Label versionValue();

    @XPath(".//*[self::button or self::a][contains(normalize-space(.), 'altra versione')]")
    Button changeVersionButton();

    VersionSelectorDrawer versionSelectorDrawer();

    @XPath(".//*[normalize-space(text())='Data di archiviazione']")
    Label archivingDateLabel();

    @XPath(".//dl//*[normalize-space(text())='Data di archiviazione']/parent::*/following-sibling::*[1]")
    Label archivingDateValue();

    @XPath(".//dl//*[normalize-space(text())='Data di archiviazione']/parent::*/following-sibling::*[1]/descendant-or-self::*[starts-with(normalize-space(text()), 'tra ') and contains(normalize-space(text()), ' giorn') or normalize-space(text())='oggi' or normalize-space(text())='archiviata']")
    Label countdown();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome fruitore']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Dal più recente') or starts-with(normalize-space(.),"
            + " 'Dal meno recente') or starts-with(normalize-space(.), 'Nome e-service ') or starts-with(normalize-space(.), 'Nome fruitore ')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultat') and not(.//*[contains(normalize-space(.), ' risultat')])]")
    Label resultsCount();

    Table consumersTable();

    Pagination pagination();

    PageSize pageSize();

    @XPath(".//*[normalize-space(text())='Non ci sono risultati per questa ricerca']")
    Label emptyState();

    @XPath(".//button[@aria-label='Visualizza richiesta di fruizione']")
    List<Button> agreementDetailButtons();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().exists(),
                Boolean.TRUE::equals,
                "ProducerEServiceMonitoringArchivingVersionsConsumersPage not loaded"
        );
    }
}
