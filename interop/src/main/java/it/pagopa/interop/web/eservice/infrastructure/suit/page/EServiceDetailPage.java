package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Alert;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceEntryRequirementsTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceGeneralInfoTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServicePurposeTemplatesFiltersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServicePurposeTemplatesTab;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail.CatalogEServiceTechnicalSpecsTab;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

@Url("${interop.web.catalog}/${eserviceId}/${descriptorId}")
public interface EServiceDetailPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//button[normalize-space()='Richiedi fruizione']")
    Button agreementButton();

    // --- HeaderInfoSection ---

    @XPath(".//h2[normalize-space(.)='Versione']")
    Label versionLabel();

    @XPath(".//h2[normalize-space(.)='Versione']/parent::div//button")
    Button versionButton();

    @XPath(".//h2[normalize-space(.)='Versione']/ancestor::*[.//div[contains(@class,'MuiChip-root')]][1]//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//button[normalize-space(.)='Vedi ultima versione']")
    Button viewLatestVersionButton();

    @XPath(".//*[contains(normalize-space(.),'Archiviazione programmata') or contains(normalize-space(.),'Sarà archiviata')]")
    Label archivingScheduleBadge();

    // --- Alerts ---

    @XPath(".//div[contains(@class,'MuiAlert-root')]")
    List<Alert> alerts();

    // --- Tabs & TabPanels ---

    Tabs tabs();

    @XPath(".//button[@role='tab' and normalize-space(.)='Informazioni generali']")
    Button generalInfoTab();

    @XPath(".//button[@role='tab' and normalize-space(.)='Requisiti di accesso']")
    Button entryRequirementsTab();

    @XPath(".//button[@role='tab' and normalize-space(.)='Specifiche tecniche']")
    Button technicalSpecsTab();

    @XPath(".//button[@role='tab' and normalize-space(.)='Template finalità']")
    Button purposeTemplatesTab();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    CatalogEServiceGeneralInfoTab generalInfoTabPanel();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    CatalogEServiceEntryRequirementsTab entryRequirementsTabPanel();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    CatalogEServiceTechnicalSpecsTab technicalSpecsTabPanel();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    CatalogEServicePurposeTemplatesTab purposeTemplatesTabPanel();

    @XPath("//div[contains(@class,'MuiDrawer-paper')]")
    CatalogEServicePurposeTemplatesFiltersDrawer purposeTemplatesFiltersDrawer();

    // --- Legacy selectors kept for backward compatibility (WebEServiceDetailsCatalogPageContractTest) ---

    @XPath(".//h2[normalize-space()='Soglie e attributi']")
    Label thresholdsAndAttributesTitle();

    @XPath(".//h3[normalize-space()='Soglie di chiamate API']")
    Label apiCallsThresholdTitle();

    @XPath(".//h3[normalize-space()='Soglie di chiamate API personalizzate']")
    Label customApiCallsThresholdTitle();

    @XPath(".//p[normalize-space()='Soglia giornaliera per fruitore']/parent::div/following-sibling::div//span")
    Label consumerDailyThreshold();

    @XPath(".//p[normalize-space()='Soglia giornaliera totale']/parent::div/following-sibling::div//span")
    Label totalDailyThreshold();

    @XPath(".//p[normalize-space()='Per il tuo ente']/parent::div/following-sibling::div//span")
    Label yourTenantDailyThreshold();

    @XPath(".//h3[normalize-space()='Soglie di chiamate API personalizzate']/ancestor::section[1]//p[not(normalize-space()='Per il tuo ente')]/parent::div/following-sibling::div//span")
    Label otherTenantDailyThreshold();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                Boolean::booleanValue,
                "E-service detail page title did not load within the expected time"
        );
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(breadcrumbs().getLastItemText()).as("Breadcrumbs last item text").isEqualTo("Visualizza e-service");
            softly.assertThat(agreementButton().get(Gettable.FindPolicy.PRESENT)).as("Request agreement button").isPresent();
        });
    }
}
