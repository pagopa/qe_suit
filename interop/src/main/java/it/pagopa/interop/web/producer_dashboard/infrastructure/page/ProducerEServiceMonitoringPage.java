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
import it.pagopa.infrastructure.suit.component.mui.Tabs;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.ConsumersByKindCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.ConsumersByVersionCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.NewPurposesCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.PendingAgreementsCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.PendingQuotaChangesCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.SaturationIndicator;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.TotalConsumptionCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.VersionSelectorDrawer;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** D1-D8: Monitoraggio. SRS section title used; confirm final design wording. */
@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}?tab=monitoring")
public interface ProducerEServiceMonitoringPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    Tabs tabs();

    @XPath(".//button[normalize-space(.)='Monitoraggio']")
    Tabs.Tab monitoringTab();

    @XPath(".//*[normalize-space(text())='Consumo previsto, finalità e cambio di stima']")
    Label consumptionHeading();

    @XPath(".//*[normalize-space(text())='Versioni dell’e-service e richieste di fruizione']")
    Label versionsHeading();

    @XPath(".//h2[normalize-space(.)='Versione']/following-sibling::button[1]")
    Button changeVersionButton();

    @XPath(".//*[@role='dialog' and .//*[normalize-space(.)='Stato versioni']]//a[starts-with(normalize-space(.), 'Versione ')]")
    List<Button> versionDialogLinks();

    VersionSelectorDrawer versionSelectorDrawer();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[1]")
    TotalConsumptionCard totalConsumptionCard();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[2]")
    NewPurposesCard pendingPurposesCard();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[3]")
    PendingQuotaChangesCard pendingQuotaChangesCard();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[4]")
    ConsumersByVersionCard consumersByVersionCard();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[5]")
    ConsumersByKindCard consumersByKindCard();

    @XPath("(.//section[contains(concat(' ', normalize-space(@class), ' '), ' MuiCard-root ') and @aria-labelledby and ./h3])[6]")
    PendingAgreementsCard pendingAgreementsCard();

    @XPath(".//*[normalize-space(text())='Consumi previsti della soglia per fruitore']")
    Label consumerSaturationHeading();

    @XPath(".//table[.//*[normalize-space(.)='Percentuale soglia per fruitore']]")
    Table consumerSaturationTable();

    @XPath(".//section[@aria-labelledby = .//*[@id and normalize-space(.)='Consumi previsti della soglia per fruitore']/@id]"
            + "//*[@id='rows-per-page-select' or @id='items-per-page-select' or (@role='combobox' and ancestor::*[@data-testid='items-per-page-select'])]")
    PageSize consumerPreviewSize();

    @XPath(".//section[@aria-labelledby = .//*[@id and normalize-space(.)='Consumi previsti della soglia per fruitore']/@id]"
            + "//nav[contains(@class, 'MuiPagination-root')]")
    Pagination consumerPreviewPagination();

    @XPath(".//button[normalize-space(.)='Vai a tutti i consumi previsti' or normalize-space(.)='Vedi tutti i consumi per fruitore']")
    Button viewAllConsumersButton();

    @XPath(".//button[starts-with(@aria-label, 'Vedi consumi previsti e finalità del fruitore ')]")
    List<Button> consumerDetailButtons();

    @XPath(".//table[.//*[normalize-space(.)='Percentuale soglia per fruitore']]//td[contains(normalize-space(.), '%')]")
    List<Label> saturationPercentages();

    @XPath(".//section[@aria-labelledby = .//*[@id and normalize-space(.)='Consumi previsti della soglia per fruitore']/@id]"
            + "//*[normalize-space(text())='Non ci sono risultati per questa ricerca' or normalize-space(text())='Non ci sono fruitori con finalità attive per questo e-service']")
    Label consumerSaturationEmptyState();

    @XPath(".//table[.//*[normalize-space(.)='Percentuale soglia per fruitore']]//td[.//*[contains(normalize-space(text()), '%')]]")
    List<SaturationIndicator> saturationIndicators();

    @XPath(".//*[normalize-space(text())='Versioni in fase di archiviazione']")
    Label archivingHeading();

    @XPath(".//table[.//*[normalize-space(.)='Data di archiviazione']]")
    Table archivingTable();

    @XPath(".//button[starts-with(@aria-label, 'Vedi i fruitori')]")
    List<Button> archivingDetailButtons();

    @XPath(".//*[normalize-space(text())='Non ci sono versioni in fase di archiviazione']")
    Label archivingEmptyState();

    @XPath(".//table[.//*[normalize-space(.)='Percentuale soglia per fruitore']]"
            + "//*[contains(@class, 'MuiChip-root') and contains(normalize-space(.), 'soglia personalizzata')]")
    List<Chip> customThresholdBadges();

    @XPath("//*[@role='tooltip' and starts-with(normalize-space(.), 'Attributo certificato:')]")
    Label customThresholdTooltip();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> monitoringTab().exists() && monitoringTab().isActive()
                        && pageTitle().exists(),
                loaded -> loaded,
                "ProducerEServiceMonitoringPage not loaded"
        );
    }
}
