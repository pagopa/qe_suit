package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Tabs;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateDetailsTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateLinkedResourcesTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateRiskAnalysisTabPanel;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateUpdateMetadataDrawer;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/fruizione/template-finalita/${templateId}")
public interface ConsumerMyPurposeTemplateDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//button[normalize-space()='Usa template']")
    Button useTemplateButton();

    @XPath(".//button[normalize-space()='Sospendi']")
    Button suspendButton();

    @XPath(".//button[normalize-space()='Archivia']")
    Button archiveButton();

    @XPath(".//button[normalize-space()='Elimina']")
    Button deleteButton();

    @XPath(".//button[normalize-space()='Attiva']")
    Button activateButton();

    Tabs tabs();

    @XPath(".//*[@role='tablist']")
    Component tabList();

    @XPath(".//button[@role='tab' and normalize-space()='Dettaglio template']")
    Button detailsTabButton();

    @XPath(".//button[@role='tab' and normalize-space()='E-service e template e-service suggeriti']")
    Button linkedResourcesTabButton();

    @XPath(".//button[@role='tab' and normalize-space()='Analisi del rischio']")
    Button riskAnalysisTabButton();

    @XPath(".//div[@role='tabpanel' and contains(@id,'-P-details')]")
    PurposeTemplateDetailsTabPanel detailsTabPanel();

    @XPath(".//div[@role='tabpanel' and contains(@id,'-P-linkedResources')]")
    PurposeTemplateLinkedResourcesTabPanel linkedResourcesTabPanel();

    @XPath(".//div[@role='tabpanel' and contains(@id,'-P-riskAnalysis')]")
    PurposeTemplateRiskAnalysisTabPanel riskAnalysisTabPanel();

    PurposeTemplateUpdateMetadataDrawer updateMetadataDrawer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = title().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Purpose Template details page did not load within the expected time"
        );
    }
}
