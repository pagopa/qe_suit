package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Alert;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.PageSize;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.DashboardSortingMenu;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.PurposeFiltersDrawer;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** D11: consumer purposes and consumption for a selected version. */
@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}/monitoraggio/fruitori/${consumerId}")
public interface ProducerDashboardConsumerEServiceDetailPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='Vedi i consumi previsti e le finalità create dal fruitore per questo e-service.']")
    Label description();

    @XPath(".//dt[normalize-space(.)='E-service']")
    Label eserviceLabel();

    
    @XPath(".//dt[normalize-space(.)='E-service']/following-sibling::dd[1]/span[1]")
    Label eserviceValue();

    @XPath(".//dt[normalize-space(.)='Fruitore']")
    Label consumerLabel();

    
    @XPath(".//dt[normalize-space(.)='Fruitore']/following-sibling::dd[1]")
    Label consumerValue();

    @XPath(".//a[starts-with(@aria-label, 'Vedi la versione ')]")
    List<Link> otherVersionLinks();

    @XPath(".//dt[normalize-space(.)='Soglia per fruitore']")
    Label perConsumerThresholdLabel();
    
    @XPath(".//dt[normalize-space(.)='Soglia per fruitore']/following-sibling::dd[1]/span[1]")
    Label perConsumerThresholdValue();

    @XPath(".//*[contains(@class, 'MuiChip-root') and contains(normalize-space(.), 'soglia personalizzata')]")
    Chip customThresholdBadge();

    @XPath("//*[@role='tooltip' and starts-with(normalize-space(.), 'Attributo certificato:')]")
    Label customThresholdTooltip();

    @XPath(".//dt[normalize-space(.)='Stima totale chiamate approvate' or normalize-space(.)='Stima totale chiamate richieste']")
    Label approvedCallsLabel();

    @XPath(".//dt[normalize-space(.)='Stima totale chiamate approvate' or normalize-space(.)='Stima totale chiamate richieste']/following-sibling::dd[1]/span[1]")
    Label approvedCallsValue();

    @XPath(".//*[contains(@class, 'MuiChip-root') and contains(normalize-space(.), '%')]")
    Chip saturationBadge();

    @XPath(".//*[normalize-space(text())='Hai delle finalità in attesa di approvazione']")
    Label waitingApprovalMessage();

    @XPath(".//*[contains(@class, 'MuiAlert-root') and contains(normalize-space(.), 'Hai delle finalità in attesa di approvazione')]")
    Alert waitingApprovalAlert();

    @XPath(".//button[normalize-space(.)='Vai alle finalità da approvare']")
    Button pendingPurposesButton();

    @XPath(".//input[@id = //label[normalize-space(.)='Cerca per nome finalità']/@for]")
    TextField searchInput();

    @XPath(".//button[normalize-space(.)='Cerca']")
    Button searchButton();

    @XPath(".//button[normalize-space(.)='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//button[starts-with(normalize-space(.), 'Dal più recente') or starts-with(normalize-space(.),"
            + " 'Dal meno recente') or starts-with(normalize-space(.), 'Nome finalità (')]")
    DashboardSortingMenu sortingMenu();

    @XPath(".//*[contains(normalize-space(.), ' risultati') and not(.//*[contains(normalize-space(.), ' risultati')])]")
    Label resultsCount();

    @XPath(".//button[normalize-space(.)='Filtri avanzati']")
    Button stateFiltersButton();

    PurposeFiltersDrawer purposeFiltersDrawer();

    Table purposesTable();

    Pagination pagination();

    PageSize pageSize();

    @XPath(".//*[normalize-space(text())='Nessuna finalità trovata']")
    Label emptyState();

    @XPath(".//*[@role='img' and @aria-label='Hai una richiesta di cambio stima in attesa']")
    List<Label> pendingQuotaChangeBadges();

    @XPath("//*[@role='tooltip' and normalize-space(.)='Hai una richiesta di cambio stima in attesa']")
    Label pendingQuotaChangeTooltip();

    @XPath(".//a[starts-with(@aria-label, 'Vedi la finalità ')]")
    List<Link> purposeDetailLinks();

    @XPath(".//*[@role='alert' and contains(normalize-space(.), 'Questo ente non ha finalità per questa versione dell’e-service.')]")
    Alert noRelationshipAlert();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                title -> !title.isBlank() && description().exists(),
                "ProducerDashboardConsumerEServiceDetailPage not loaded"
        );
    }


    @Url("${interop.web.base-url}/erogazione/panoramica/fruitori/${consumerId}/e-service/${eserviceId}/${descriptorId}")
    interface DashboardOrigin extends ProducerDashboardConsumerEServiceDetailPage {
    }
}
