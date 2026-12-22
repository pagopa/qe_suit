package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

public interface PurposeTemplateSummaryLinkedResourceAccordion extends Component {

    @XPath(".//div[contains(@class,'MuiAccordionSummary-root') and @role='button']")
    Button header();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-content')]//h6[contains(@class,'MuiTypography-subtitle2')]")
    Label stepNumber();

    @XPath(".//div[contains(@class,'MuiAccordionSummary-content')]//h6[contains(@class,'MuiTypography-h6')]")
    Label title();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[contains(normalize-space(.),'Non hai indicato e-service')]")
    Label noLinkedResourcesMessage();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//p[.//a]")
    List<Label> linkedResourceEntries();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//a")
    List<Link> linkedResourceLinks();

    @XPath(".//div[contains(@class,'MuiAccordionDetails-root')]//div[@role='alert']")
    Alert orphanResourcesAlert();

    default String getAriaExpanded() {
        return header().get(FindPolicy.PRESENT)
                .orElseThrow(() -> new IllegalStateException(
                        "Header dell'accordion 'E-service e template e-service suggeriti' non trovato"
                ))
                .getAttributes()
                .get("aria-expanded");
    }

    default void expandAndAwait() {
        if (!"true".equals(getAriaExpanded())) {
            header().click();
            PollingUtils.pollUntil(
                    this::getAriaExpanded,
                    "true"::equals,
                    "L'accordion 'E-service e template e-service suggeriti' non si è espanso"
            );
        }
    }
}

