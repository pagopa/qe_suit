package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryGeneralInfoAccordion;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryLinkedResourceAccordion;
import it.pagopa.interop.web.purpose_template.infrastructure.page.component.PurposeTemplateSummaryRiskAnalysisAccordion;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.purpose-template}/${templateId}/modifica/riepilogo")
public interface PurposeTemplateCreationSummaryPage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/ancestor::div[1]//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//div[contains(@class,'MuiAccordion-root') and .//div[contains(@class,'MuiAccordionSummary-root')]//h6[normalize-space(.)='Informazioni generali']]")
    PurposeTemplateSummaryGeneralInfoAccordion generalInfoAccordion();

    @XPath(".//div[contains(@class,'MuiAccordion-root') and .//div[contains(@class,'MuiAccordionSummary-root')]//h6[normalize-space(.)='E-service e template e-service suggeriti']]")
    PurposeTemplateSummaryLinkedResourceAccordion linkedResourceAccordion();

    @XPath(".//div[contains(@class,'MuiAccordion-root') and .//div[contains(@class,'MuiAccordionSummary-root')]//h6[normalize-space(.)='Analisi del rischio']]")
    PurposeTemplateSummaryRiskAnalysisAccordion riskAnalysisAccordion();

    @XPath(".//button[contains(@class,'MuiButton-textError') and normalize-space(.)='Elimina bozza']")
    Button deleteDraftButton();

    @XPath(".//button[contains(@class,'MuiButton-textPrimary') and normalize-space(.)='Modifica bozza']")
    Button editDraftButton();

    @XPath(".//button[contains(@class,'MuiButton-containedPrimary') and normalize-space(.)='Pubblica']")
    Button publishButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank()
                            && generalInfoAccordion().exists(Gettable.FindPolicy.PRESENT);
                },
                isLoaded -> isLoaded,
                "Purpose Template Creation Summary page did not load within the expected time"
        );
    }

}
