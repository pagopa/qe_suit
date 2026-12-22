package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogDetailsTab;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogLinkedResourcesTab;
import it.pagopa.interop.web.purpose.infrastructure.page.component.PurposeTemplateCatalogRiskAnalysisTab;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

@Url("${interop.web.base-url}/fruizione/catalogo-template-finalita/${templateId}")
public interface ConsumerPurposeTemplateDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[contains(@class,'MuiChip-root') and not(ancestor::div[@role='tabpanel'])]")
    Chip statusChip();

    @XPath(".//button[normalize-space()='Usa template']")
    Button useTemplateButton();

    @XPath(".//button[normalize-space()='Sospendi']")
    Button suspendButton();

    @XPath(".//button[normalize-space()='Archivia']")
    Button archiveButton();

    @XPath(".//button[@role='tab' and normalize-space()='Dettaglio template']")
    Button detailsTabButton();

    @XPath(".//button[@role='tab' and normalize-space()='E-service e template e-service suggeriti']")
    Button linkedResourcesTabButton();

    @XPath(".//button[@role='tab' and normalize-space()='Analisi del rischio']")
    Button riskAnalysisTabButton();

    @XPath(".//div[@role='tabpanel' and contains(@id,'P-details')]")
    PurposeTemplateCatalogDetailsTab detailsTabPanel();

    @XPath(".//div[@role='tabpanel' and contains(@id,'P-linkedResources')]")
    PurposeTemplateCatalogLinkedResourcesTab linkedResourcesTabPanel();

    @XPath(".//div[@role='tabpanel' and contains(@id,'P-riskAnalysis')]")
    PurposeTemplateCatalogRiskAnalysisTab riskAnalysisTabPanel();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    List<String> breadcrumbs = breadcrumbs().items().stream().map(Readable::read).toList();
                    List<String> expectedBreadcrumbs = List.of("Fruizione", "Tutti i template finalità", "Visualizza template");
                    for(int i = 0; i < expectedBreadcrumbs.size(); i++) {
                        if(!breadcrumbs.get(i).equals(expectedBreadcrumbs.get(i)))
                            return false;
                    }
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Purpose Template details page did not load within the expected time"
        );
    }
}
