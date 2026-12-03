package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * Pannello della tab "Requisiti di accesso" del dettaglio e-service (catalogo, lato fruitore):
 * soglie di chiamate API (standard e personalizzate) e attributi richiesti.
 */
public interface EServiceEntryRequirementsPanel extends Component {

    String SECTION_THRESHOLDS_AND_ATTRIBUTES = "SOGLIE E ATTRIBUTI";
    String SECTION_DESCRIPTION = "Qui trovi le soglie e gli attributi che sono richiesti per la fruizione di questo e-service.";
    String SUBSECTION_API_THRESHOLDS = "Soglie di chiamate API";
    String SUBSECTION_CUSTOM_API_THRESHOLDS = "Soglie di chiamate API personalizzate";
    String SUBSECTION_ATTRIBUTES = "Attributi";
    String NO_ATTRIBUTES_MESSAGE = "Questo e-service non richiede attributi";

    //----------HEADER---------
    // Testo maiuscolo nel DOM: confronto case-insensitive per robustezza
    @XPath(".//h2[translate(normalize-space(), 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ')='" + SECTION_THRESHOLDS_AND_ATTRIBUTES + "']")
    Label thresholdsAndAttributesTitle();

    @XPath(".//p[contains(normalize-space(), 'soglie e gli attributi')]")
    Label description();

    //----------SOGLIE DI CHIAMATE API---------
    @XPath(".//h3[normalize-space()='" + SUBSECTION_API_THRESHOLDS + "']")
    Label apiCallsThresholdTitle();

    @XPath(".//p[normalize-space()='Soglia giornaliera per fruitore']/parent::div/following-sibling::div//span")
    Label consumerDailyThreshold();

    @XPath(".//p[normalize-space()='Soglia giornaliera totale']/parent::div/following-sibling::div//span")
    Label totalDailyThreshold();

    //----------SOGLIE PERSONALIZZATE (presenti solo con soglie custom sugli attributi)---------
    @XPath(".//h3[normalize-space()='" + SUBSECTION_CUSTOM_API_THRESHOLDS + "']")
    Label customApiCallsThresholdTitle();

    @XPath(".//p[normalize-space()='Per il tuo ente']/parent::div/following-sibling::div//span")
    Label yourTenantDailyThreshold();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_CUSTOM_API_THRESHOLDS + "']/ancestor::section[1]//p[not(normalize-space()='Per il tuo ente')]/parent::div/following-sibling::div//span")
    Label otherTenantDailyThreshold();

    //----------ATTRIBUTI---------
    @XPath(".//h3[normalize-space()='" + SUBSECTION_ATTRIBUTES + "']")
    Label attributesTitle();

    // Card mostrata quando l'e-service non richiede attributi
    @XPath(".//section[.//h3[normalize-space()='" + SUBSECTION_ATTRIBUTES + "']]//*[contains(@class, 'MuiCardHeader-title')]")
    Label noAttributesMessage();
}
