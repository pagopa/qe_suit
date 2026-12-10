package it.pagopa.interop.web.eservice.infrastructure.page.component.producer_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * Tab "Requisiti di accesso" del dettaglio e-service lato erogatore (redesign, Figma p40).
 * Mappato da Figma senza HTML: selettori ancorati ai testi, da confermare al primo run.
 */
public interface ProducerEServiceEntryRequirementsPanel extends Component {

    String SECTION_DESCRIPTION = "Qui trovi le soglie e gli attributi che sono richiesti per la fruizione di questo e-service.";
    String SUBSECTION_API_THRESHOLDS = "Soglie di chiamate API";
    String LABEL_CONSUMER_DAILY_THRESHOLD = "Soglia giornaliera per fruitore";
    String LABEL_TOTAL_DAILY_THRESHOLD = "Soglia giornaliera totale";
    String BTN_ADD_ATTRIBUTES = "Aggiungi attributi";

    @XPath(".//p[contains(normalize-space(), 'soglie e gli attributi')]")
    Label description();

    @XPath(".//*[self::h2 or self::h3][normalize-space()='" + SUBSECTION_API_THRESHOLDS + "']")
    Label apiCallsThresholdTitle();

    @XPath(".//p[normalize-space()='" + LABEL_CONSUMER_DAILY_THRESHOLD + "']/parent::div/following-sibling::div")
    Label consumerDailyThreshold();

    @XPath(".//p[normalize-space()='" + LABEL_TOTAL_DAILY_THRESHOLD + "']/parent::div/following-sibling::div")
    Label totalDailyThreshold();

    @XPath("(.//button[normalize-space()='" + BTN_ADD_ATTRIBUTES + "'])[1]")
    Button addAttributesButton();
}
