package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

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

    // Da Figma: con almeno un attributo richiesto la sezione si divide per tipologia
    String SUBSECTION_CERTIFIED_ATTRIBUTES = "Attributi certificati";
    String SUBSECTION_VERIFIED_ATTRIBUTES = "Attributi verificati";
    String SUBSECTION_DECLARED_ATTRIBUTES = "Attributi dichiarati";
    String CERTIFIED_ATTRIBUTES_DESCRIPTION = "Sono attributi certificati da una fonte autoritativa riconosciuta.";
    String NO_VERIFIED_ATTRIBUTES_MESSAGE = "Questo e-service non richiede attributi verificati";
    String NO_DECLARED_ATTRIBUTES_MESSAGE = "Questo e-service non richiede attributi dichiarati";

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

    //----------SOGLIE PERSONALIZZATE (presenti solo con soglie custom sugli attributi; non presenti nel Figma fruitore)---------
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

    //----------ATTRIBUTI PER TIPOLOGIA (solo con almeno un attributo richiesto; selettori da confermare con l'HTML)---------
    @XPath(".//h3[normalize-space()='" + SUBSECTION_CERTIFIED_ATTRIBUTES + "']")
    Label certifiedAttributesTitle();

    @XPath(".//p[normalize-space()='" + CERTIFIED_ATTRIBUTES_DESCRIPTION + "']")
    Label certifiedAttributesDescription();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_VERIFIED_ATTRIBUTES + "']")
    Label verifiedAttributesTitle();

    @XPath(".//section[.//h3[normalize-space()='" + SUBSECTION_VERIFIED_ATTRIBUTES + "']]//*[contains(@class, 'MuiCardHeader-title')]")
    Label noVerifiedAttributesMessage();

    @XPath(".//h3[normalize-space()='" + SUBSECTION_DECLARED_ATTRIBUTES + "']")
    Label declaredAttributesTitle();

    @XPath(".//section[.//h3[normalize-space()='" + SUBSECTION_DECLARED_ATTRIBUTES + "']]//*[contains(@class, 'MuiCardHeader-title')]")
    Label noDeclaredAttributesMessage();

    //----------REQUISITI CERTIFICATI (Figma p31: "Requisito N | Attributi certificati", attributi in OR)---------
    // Da confermare al primo run (mappato da Figma, senza HTML): card ancorata al testo "Requisito",
    // il testo letto contiene titolo, indicazione, nomi degli attributi e separatori "OPPURE".
    String REQUIREMENT_PREFIX = "Requisito";
    // Da Figma, ricostruito dal text layer ("Possiedi almeno uno di questi attributi.")
    String REQUIREMENT_HINT_FRAGMENT = "almeno uno di questi attributi";
    String OR_SEPARATOR = "OPPURE";

    @XPath(".//*[contains(@class, 'MuiCard-root')][.//*[starts-with(normalize-space(), '" + REQUIREMENT_PREFIX + "')]]")
    List<Label> certifiedRequirementCards();

    //----------STATI DEL REQUISITO (Figma: verde posseduto, giallo da verificare, rosso non posseduto)---------
    // Il colore è CSS: lo stato si riconosce dal testo che il Figma associa a ciascun colore
    String REQUIREMENT_SATISFIED_HINT = "Possiedi almeno uno di questi attributi";
    String REQUIREMENT_TO_VERIFY_HINT_FRAGMENT = "deve verificare se possiedi almeno uno di questi attributi";
    String REQUIREMENT_MISSING_HINT = "Per ora non possiedi nessuno di questi attributi";
    String VERIFIED_REQUIREMENT_LABEL = "Attributi Verificati";

    // Spunta verde sugli attributi posseduti (Figma, mappata senza HTML: da confermare al primo run)
    @XPath(".//*[contains(@class, 'MuiCard-root')]//*[@data-testid='CheckCircleIcon' or @data-testid='CheckCircleRoundedIcon']")
    List<Label> ownedAttributeMarks();
}
