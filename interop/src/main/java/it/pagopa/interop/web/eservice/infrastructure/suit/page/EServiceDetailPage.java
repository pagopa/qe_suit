package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServicePurposeTemplatesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.detail.EServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.SoftAssertions;

@Url("${interop.web.catalog}/${eserviceId}/${descriptorId}")
public interface EServiceDetailPage extends Page {

    String TAB_GENERAL_INFO = "Informazioni generali";
    String TAB_ENTRY_REQUIREMENTS = "Requisiti di accesso";
    String TAB_TECHNICAL_SPECS = "Specifiche tecniche";
    String TAB_PURPOSE_TEMPLATES = "Template finalità";
    String VERSION_TITLE = "Versione";

    @XPath(".//h1")
    Readable<String> pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//button[normalize-space()='Richiedi fruizione']")
    Button agreementButton();

    // Error path (Figma): mostrato solo se l'ente non possiede gli attributi richiesti per la fruizione
    @XPath(".//*[contains(@class, 'MuiAlert-root')][contains(normalize-space(), 'non possiede gli attributi necessari')]")
    Label missingAttributesAlert();

    //----------HEADER VERSIONE---------
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']")
    Label versionTitle();

    // Numero della versione visualizzata (es. "1")
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']/following-sibling::button")
    Button versionButton();

    // Stato della versione (es. "attiva")
    @XPath(".//h2[normalize-space()='" + VERSION_TITLE + "']/following-sibling::div//*[contains(@class, 'MuiChip-root')]")
    Chip versionStateChip();

    //----------TAB (id stabili per suffisso: -T-<key> / -P-<key>)---------
    @XPath(".//button[@role='tab'][contains(@id, '-T-generalInfo')]")
    Tabs.Tab generalInfoTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-entryRequirements')]")
    Tabs.Tab entryRequirementsTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-technicalSpecs')]")
    Tabs.Tab technicalSpecsTab();

    @XPath(".//button[@role='tab'][contains(@id, '-T-purposeTemplates')]")
    Tabs.Tab purposeTemplatesTab();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-generalInfo')]")
    EServiceGeneralInfoPanel generalInfoPanel();

    default void openGeneralInfoTab() {
        generalInfoTab().click();
    }

    default void openEntryRequirementsTab() {
        entryRequirementsTab().click();
    }

    default void openTechnicalSpecsTab() {
        technicalSpecsTab().click();
    }

    default void openPurposeTemplatesTab() {
        purposeTemplatesTab().click();
    }

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-entryRequirements')]")
    EServiceEntryRequirementsPanel entryRequirementsPanel();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-technicalSpecs')]")
    EServiceTechnicalSpecsPanel technicalSpecsPanel();

    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-purposeTemplates')]")
    EServicePurposeTemplatesPanel purposeTemplatesPanel();

    @Override
    default void assertLoaded() {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(breadcrumbs().getLastItemText()).as("Breadcrumbs last item text").isEqualTo("Visualizza e-service");
            softly.assertThat(agreementButton().get(Gettable.FindPolicy.PRESENT)).as("Request agreement button").isPresent();
        });
    }
}
