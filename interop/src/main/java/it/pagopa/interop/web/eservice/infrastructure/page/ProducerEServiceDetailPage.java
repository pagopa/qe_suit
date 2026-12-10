package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Dialog;
import it.pagopa.infrastructure.suit.component.Drawer;
import it.pagopa.infrastructure.suit.component.Snackbar;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.page.component.EServiceArchivingDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceEntryRequirementsPanel;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceGeneralInfoPanel;
import it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail.ProducerEServiceTechnicalSpecsPanel;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;

import java.util.List;

@Url("${interop.web.producer-e-service-list}/${eserviceId}/${descriptorId}")
public interface ProducerEServiceDetailPage extends Page {

    @XPath(".//h1")
    Readable<String> pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath(".//button[@aria-label='Apri men\u00f9 delle azioni']")
    Button actionsMenuButton();

    default Button getActionsMenuButton() {
        return actionsMenuButton();
    }

    @XPath("//ul[@role='menu']")
    Component actionsMenu();

    @XPath("//ul[@role='menu']/li[@role='menuitem']")
    Component actionsMenuItems();

    @XPath("//li[@role='menuitem' and normalize-space(.)='Duplica e-service']")
    Button duplicateEServiceButton();

    @XPath("//li[@role='menuitem' and normalize-space(.)='Archivia e-service']")
    Button getArchiveEServiceButton();

    @XPath("//div[@role='dialog' and .//*[normalize-space(.)='Archivia e-service']]")
    EServiceArchivingDialog getArchivingDialog();

    @XPath("//div[@role='dialog' and .//*[normalize-space(.)='Richiedi archiviazione e-service']]")
    EServiceArchivingDialog getArchivingRequestDialog();

    @XPath("//div[@role='dialog' and .//*[normalize-space(.)='Conferma clonazione e-service']]")
    Dialog duplicationConfirmationDialog();

    EServiceEditPage duplicatedEServicePage();

    default void duplicateEService() {
        actionsMenuButton().click();
        Assertions.assertThat(duplicateEServiceButton().get(Gettable.FindPolicy.CLICKABLE))
                .as("Duplica e-service is visible and enabled")
                .isPresent();
        duplicateEServiceButton().click();
        duplicationConfirmationDialog().confirmBtn().click();
    }

    @XPath("(.//button[normalize-space()='Aggiungi attributi'])[1]")
    Button addAttributesButton();

    @XPath(".//button[contains(normalize-space(.), 'analisi del rischio di questo e-service')]")
    Button watchRiskAnalysisAssociatedButton();

    @XPath("//div[contains(@class, 'MuiDrawer-root')]//button[normalize-space()='Salva modifiche']")
    Button attributesDrawerSaveButton();

    @XPath("//main[not(//div[contains(@class, 'MuiDrawer-root') and not(@aria-hidden='true')])]")
    Drawer closedAttributesDrawer();

    @XPath("//main[not(//div[contains(@class, 'MuiSnackbar-root')]//div[contains(@class, 'MuiAlert-standardError') or contains(@class, 'MuiAlert-outlinedError')])]")
    Snackbar noErrorSnackbar();

    //----------REDESIGN (Figma p38-56): mappato senza HTML, selettori ancorati ai testi, da confermare al primo run---------
    String TAB_GENERAL_INFO = "Informazioni generali";
    String TAB_TECHNICAL_SPECS = "Specifiche tecniche";
    String TAB_ENTRY_REQUIREMENTS = "Requisiti di accesso";
    String BTN_SUSPEND_VERSION = "Sospendi versione";
    String BTN_CREATE_NEW_VERSION = "Crea nuova versione";
    String BTN_CANCEL_ARCHIVING = "Annulla archiviazione e-service";
    // Ultimo breadcrumb: "Gestisci e-service" da Figma, "Visualizza e-service" nella UI attuale
    String BREADCRUMB_LAST_FIGMA = "Gestisci e-service";
    String BREADCRUMB_LAST_CURRENT = "Visualizza e-service";

    // Stato della versione nell'header (es. "attiva", "sospeso")
    @XPath("(.//*[contains(@class, 'MuiChip-root')])[1]")
    Chip versionStateChip();

    @XPath(".//button[normalize-space()='" + BTN_SUSPEND_VERSION + "']")
    Button suspendVersionButton();

    @XPath(".//button[normalize-space()='" + BTN_CREATE_NEW_VERSION + "']")
    Button createNewVersionButton();

    @XPath(".//button[normalize-space()='" + BTN_CANCEL_ARCHIVING + "']")
    Button cancelArchivingButton();

    @XPath(".//button[@role='tab']")
    List<Tabs.Tab> tabs();

    @XPath(".//button[@role='tab'][normalize-space()='" + TAB_GENERAL_INFO + "']")
    Tabs.Tab generalInfoTab();

    @XPath(".//button[@role='tab'][normalize-space()='" + TAB_TECHNICAL_SPECS + "']")
    Tabs.Tab technicalSpecsTab();

    @XPath(".//button[@role='tab'][normalize-space()='" + TAB_ENTRY_REQUIREMENTS + "']")
    Tabs.Tab entryRequirementsTab();

    // Pannello della tab attiva (i pannelli nascosti hanno l'attributo hidden)
    @XPath(".//div[@role='tabpanel'][not(@hidden)]")
    ProducerEServiceGeneralInfoPanel generalInfoPanel();

    @XPath(".//div[@role='tabpanel'][not(@hidden)]")
    ProducerEServiceTechnicalSpecsPanel technicalSpecsPanel();

    @XPath(".//div[@role='tabpanel'][not(@hidden)]")
    ProducerEServiceEntryRequirementsPanel entryRequirementsPanel();

    default void openTechnicalSpecsTab() {
        technicalSpecsTab().click();
    }

    default void openEntryRequirementsTab() {
        entryRequirementsTab().click();
    }

    @Override
    default void assertLoaded() {
        Assertions.assertThat(breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs")
                .hasSize(3)
                .startsWith("Erogazione", "I miei e-service")
                .last().isIn(BREADCRUMB_LAST_FIGMA, BREADCRUMB_LAST_CURRENT);
        PollingUtils.pollUntil(
                () -> {
                    String name = pageTitle().read();
                    return name != null && !name.isBlank();
                },
                Boolean::booleanValue,
                "Producer e-service detail page title did not load within the expected time"
        );
    }
}
