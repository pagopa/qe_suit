package it.pagopa.interop.web.producer_dashboard.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.PageSize;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.AgreementPurposeAlignmentCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.AveragePurposesCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.ConsumersCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.EServiceStatusCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.PendingAgreementsCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.PendingPurposesCard;
import it.pagopa.interop.web.producer_dashboard.infrastructure.page.component.SaturationIndicator;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** P1-P8: provider overview. Functional card and table accessors. */
@Url("${interop.web.base-url}/erogazione/panoramica")
public interface ProducerDashboardPage extends Page {

    String TITLE = "Panoramica";

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//*[normalize-space(text())='In questa pagina trovi una visione completa di come stanno andando i tuoi e-service e se ci sono delle azioni da fare.']")
    Label description();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Stato dei tuoi e-service']]")
    EServiceStatusCard eservicesCard();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Richieste di fruizione in"
            + " attesa di approvazione']]")
    PendingAgreementsCard pendingAgreementsCard();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Finalità in attesa di approvazione']]")
    PendingPurposesCard pendingPurposesCard();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Fruitori dei tuoi e-service']]")
    ConsumersCard consumersCard();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Dettaglio fruitori per stato fruizione e finalità']]")
    AgreementPurposeAlignmentCard agreementPurposeAlignmentCard();

    @XPath(".//*[contains(@class, 'MuiCard-root') and .//*[normalize-space(.)='Media di finalità per e-service']]")
    AveragePurposesCard averagePurposesCard();

    @XPath(".//*[normalize-space(text())='Consumi previsti della soglia totale per e-service']")
    Label saturationHeading();

    @XPath(".//*[normalize-space(text())='Vedi le versioni dei tuoi e-service ordinate per i consumi previsti della soglia totale di chiamate API.']")
    Label saturationDescription();

    @XPath(".//table[@aria-label='E-service']")
    Table saturationTable();

    @XPath(".//section[@aria-labelledby='dashboard-thresholds-title']//*[@id='rows-per-page-select' or @id='items-per-page-select' or (@role='combobox' and ancestor::*[@data-testid='items-per-page-select'])]")
    PageSize saturationPreviewSize();

    @XPath(".//section[@aria-labelledby='dashboard-thresholds-title']//nav[contains(@class, 'MuiPagination-root')]")
    Pagination saturationPagination();

    @XPath(".//button[normalize-space(.)='Vai a tutti i consumi previsti']")
    Button viewAllEServicesButton();

    @XPath(".//table[@aria-label='E-service']//button[starts-with(@aria-label, 'Vedi la versione ')]")
    List<Button> eserviceDetailButtons();

    default Button eserviceDetailButton(String eserviceName, String version) {
        return eserviceDetailButtons().stream()
                .filter(button -> button.get().orElseThrow().getAttributes().getOrDefault("aria-label", "")
                        .equals("Vedi la versione " + version + " di " + eserviceName))
                .findFirst().orElseThrow(() -> new java.util.NoSuchElementException(
                        "No detail action for " + eserviceName + " version " + version));
    }

    @XPath(".//table[@aria-label='E-service']//td[contains(normalize-space(.), '%')]")
    List<Label> saturationPercentages();

    @XPath(".//table[@aria-label='E-service']//td[.//*[contains(normalize-space(text()), '%')]]")
    List<SaturationIndicator> saturationIndicators();

    @XPath(".//*[normalize-space(text())='Non ci sono dati disponibili per il tuo ente']")
    Label saturationEmptyState();

    @XPath(".//*[normalize-space(text())='In fase di archiviazione']")
    Label archivingHeading();

    @XPath(".//*[normalize-space(text())='Vedi le versioni o gli e-service che stanno per essere archiviati e quanti fruitori ci sono.']")
    Label archivingDescription();

    @XPath(".//table[@aria-label='Nome e-service']")
    Table archivingTable();

    @XPath(".//section[@aria-labelledby='dashboard-archiving-title']//*[@id='rows-per-page-select' or @id='items-per-page-select' or (@role='combobox' and ancestor::*[@data-testid='items-per-page-select'])]")
    PageSize archivingPageSize();

    @XPath(".//section[@aria-labelledby='dashboard-archiving-title']//nav[contains(@class, 'MuiPagination-root')]")
    Pagination archivingPagination();

    @XPath(".//table[@aria-label='Nome e-service']//button[starts-with(@aria-label, 'Vai alle richieste di fruizione ricevute per ')]")
    List<Button> archivingDetailButtons();

    default Button archivingDetailButton(String eserviceName) {
        return archivingDetailButtons().stream()
                .filter(button -> button.get().orElseThrow().getAttributes().getOrDefault("aria-label", "")
                        .endsWith(eserviceName))
                .findFirst().orElseThrow(() -> new java.util.NoSuchElementException(
                        "No archiving action for " + eserviceName));
    }

    @XPath(".//*[normalize-space(text())='Non ci sono e-service o versioni in fase di archiviazione']")
    Label archivingEmptyState();

    @XPath(".//button[normalize-space(.)='Esporta']")
    Button exportButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                TITLE::equals,
                "ProducerDashboardPage not loaded"
        );
    }
}
