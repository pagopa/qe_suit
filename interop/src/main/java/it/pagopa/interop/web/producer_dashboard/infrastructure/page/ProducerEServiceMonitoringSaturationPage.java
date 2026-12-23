package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.PageSize;
import it.pagopa.infrastructure.suit.component.mui.Pagination;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardSortingMenu;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.SaturationIndicator;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.ThresholdEditorDrawer;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.VersionSelectorDrawer;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** D9: saturation by consumer for a selected version. */
@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}/monitoraggio/consumi-previsti")
public interface ProducerEServiceMonitoringSaturationPage extends Page {

    String TITLE = "Consumi previsti della soglia per fruitore";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='Vedi i fruitori dell’e-service ordinati per i consumi previsti della loro soglia di chiamate API.']")
    Label description();

    @XPath(".//*[normalize-space(text())='E-service']")
    Label versionLabel();

    @XPath(".//dl//*[normalize-space(text())='E-service']/parent::*/following-sibling::*[1]")
    Label versionValue();

    @XPath(".//*[self::button or self::a][contains(normalize-space(.), 'altra versione')]")
    Button changeVersionButton();

    VersionSelectorDrawer versionSelectorDrawer();

    @XPath(".//*[normalize-space(text())='Soglia per fruitore']")
    Label perConsumerThresholdLabel();

    @XPath(".//dl//*[normalize-space(text())='Soglia per fruitore']/parent::*/following-sibling::*[1]")
    Label perConsumerThresholdValue();

    @XPath(".//*[normalize-space(text())='Soglie personalizzate/numero totale di fruitori']")
    Label customThresholdsLabel();

    @XPath(".//dl//*[normalize-space(text())='Soglie personalizzate/numero totale di fruitori']/parent::*/following-sibling::*[1]")
    Label customThresholdsValue();

    @XPath(".//*[normalize-space(text())='Soglia totale']")
    Label totalThresholdLabel();

    @XPath(".//dl//*[normalize-space(text())='Soglia totale']/parent::*/following-sibling::*[1]")
    Label totalThresholdValue();

    @XPath(".//dl//*[normalize-space(text())='Soglia per fruitore']/parent::*/following-sibling::*[1]//button[normalize-space(.)='Modifica soglia']")
    Button modifyPerConsumerThresholdButton();

    @XPath(".//dl//*[normalize-space(text())='Soglia totale']/parent::*/following-sibling::*[1]//button[normalize-space(.)='Modifica soglia']")
    Button modifyTotalThresholdButton();

    ThresholdEditorDrawer thresholdEditorDrawer();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome fruitore']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Percentuale ') or starts-with(normalize-space(.),"
            + " 'Nome e-service ') or starts-with(normalize-space(.), 'Nome fruitore ')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultati') and not(.//*[contains(normalize-space(.), ' risultati')])]")
    Label resultsCount();

    Table consumersTable();

    Pagination pagination();

    PageSize pageSize();

    // D9 reuses the loaded, successful EmptyTableState for both empty datasets and empty searches.
    @XPath(".//*[@role='status' and @aria-live='polite'][.//*[normalize-space(.)='Non ci sono risultati per questa ricerca'"
            + " or normalize-space(.)='Non ci sono fruitori con finalità attive per questo e-service']]")
    Label emptyState();

    @XPath(".//button[starts-with(@aria-label, 'Vedi consumi previsti e finalità del fruitore ')]")
    List<Button> consumerDetailButtons();

    @XPath(".//table//td[contains(normalize-space(.), '%')]")
    List<Label> saturationPercentages();

    @XPath(".//table//td[.//*[contains(normalize-space(text()), '%')]]")
    List<SaturationIndicator> saturationIndicators();

    @XPath(".//*[contains(@class, 'MuiChip-root') and contains(normalize-space(.), 'soglia personalizzata')]")
    List<Chip> customThresholdBadges();

    @XPath("//*[@role='tooltip' and starts-with(normalize-space(.), 'Attributo certificato:')]")
    Label customThresholdTooltip();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().exists(),
                Boolean.TRUE::equals,
                "ProducerEServiceMonitoringSaturationPage not loaded"
        );
    }
}
