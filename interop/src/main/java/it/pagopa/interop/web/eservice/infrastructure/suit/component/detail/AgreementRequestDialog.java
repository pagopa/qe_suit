package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Dialog "Richiedi fruizione dell'e-service" aperto dal bottone "Richiedi fruizione" del dettaglio e-service
 * del dettaglio e-service. Per l'ente senza deleghe chiede solo conferma;
 * per il delegato chiede di scegliere l'ente fruitore tra sé stesso e gli enti deleganti.
 */
public interface AgreementRequestDialog extends Component {

    String TITLE = "Richiedi fruizione dell’e-service";
    // Usato per individuare il dialog senza dipendere dal tipo di apostrofo del titolo
    String TITLE_PREFIX = "Richiedi fruizione dell";
    String DESCRIPTION_NO_DELEGATIONS = "Conferma per procedere con la richiesta di fruizione.";
    String DESCRIPTION_DELEGATE = "Seleziona il tuo ente o un ente da cui hai ricevuto una delega. "
            + "L’ente deve possedere gli attributi certificati richiesti dall’e-service.";
    // Variante aperta da "Richiedi fruizione" nel menu quando esistono già richieste: la descrizione termina con
    // il nome dell'e-service e un punto, il bottone di conferma è "Richiedi fruizione"
    String DESCRIPTION_DELEGATE_WITH_REQUESTS_PREFIX = "Seleziona per chi vuoi creare la richiesta di fruizione dell’e-service ";
    String BTN_REQUEST = "Richiedi fruizione";
    String CONSUMER_TENANT_LABEL = "Ente fruitore";
    String ALERT_DELEGATOR_WITHOUT_ATTRIBUTES = "L’ente selezionato non possiede gli attributi certificati richiesti "
            + "dall’e-service, seleziona un altro ente.";
    String ALERT_DELEGATOR_WITH_ATTRIBUTES = "L’ente selezionato possiede gli attributi certificati richiesti "
            + "dall’e-service. Per l’approvazione saranno verificati anche gli altri requisiti di accesso.";
    String ALERT_SELF_WITHOUT_ATTRIBUTES = "Il tuo ente non possiede gli attributi certificati richiesti dall’e-service. "
            + "Puoi fare richiesta per un ente che ti ha delegato, se possiede gli attributi richiesti.";
    String ERROR_SELECT_ANOTHER_TENANT = "Seleziona un altro ente";
    String BTN_CANCEL = "Annulla";
    String BTN_CONFIRM = "Conferma";

    // E-service dell'ente stesso (l'ente è anche erogatore). Il primo testo è la descrizione per l'ente senza deleghe
    // e anche l'avviso quando il delegato sceglie sé stesso.
    String DESCRIPTION_OWN_ESERVICE = "Il tuo ente ha creato questo e-service: la richiesta di fruizione sarà approvata "
            + "automaticamente, anche senza possedere gli attributi necessari.";
    String DESCRIPTION_DELEGATE_OWN_ESERVICE = "Seleziona l’ente per cui vuoi fare una richiesta di fruizione.";
    String ALERT_DELEGATOR_WITHOUT_ATTRIBUTES_OWN_ESERVICE = "L’ente selezionato non possiede gli attributi certificati "
            + "richiesti dal tuo e-service, seleziona un altro ente.";
    String ALERT_DELEGATOR_WITH_ATTRIBUTES_OWN_ESERVICE = "Stai facendo richiesta di fruizione del tuo e-service per un ente "
            + "che ti ha delegato: per l’approvazione saranno considerati i suoi attributi.";

    // Dialog "Completa richiesta" (stessa struttura): aperto dal bottone "Completa richiesta" con più richieste in bozza
    String COMPLETE_TITLE = "Completa richiesta di fruizione dell’e-service";
    // Prefisso per individuare il dialog "Completa richiesta di fruizione"
    String COMPLETE_TITLE_PREFIX = "Completa richiesta di fruizione";
    String DESCRIPTION_COMPLETE = "Seleziona l’ente per cui vuoi completare una richiesta di fruizione.";

    // Dialog "Visualizza richiesta" (stessa struttura): aperto dal bottone "Visualizza richiesta" con più richieste;
    // il bottone di conferma si chiama "Visualizza richiesta"
    String VIEW_TITLE = "Visualizza richiesta di fruizione";
    String VIEW_TITLE_PREFIX = "Visualizza richiesta di fruizione";
    String DESCRIPTION_VIEW = "Seleziona l’ente per cui vuoi visualizzare la richiesta di fruizione.";
    String BTN_VIEW_REQUEST = "Visualizza richiesta";

    @XPath(".//button[normalize-space()='" + BTN_VIEW_REQUEST + "']")
    Button viewRequestButton();

    // Dialog "Aggiorna richiesta di fruizione" (stessa struttura): aperto da "Aggiorna a nuova versione" su una versione
    // obsoleta con più richieste. Il bottone di conferma è "Aggiorna richiesta" prima della scelta dell'ente,
    // "Conferma" dopo la scelta.
    String UPGRADE_TITLE = "Aggiorna richiesta di fruizione";
    String UPGRADE_TITLE_PREFIX = "Aggiorna richiesta di fruizione";
    String DESCRIPTION_UPGRADE = "Seleziona l’ente per cui vuoi aggiornare la richiesta di fruizione.";
    String BTN_UPGRADE_REQUEST = "Aggiorna richiesta";
    String ALERT_DELEGATOR_WITHOUT_ATTRIBUTES_NEW_VERSION = "L’ente selezionato non possiede gli attributi certificati "
            + "richiesti dalla nuova versione dell’e-service, seleziona un altro ente.";
    String ALERT_DELEGATOR_WITH_ATTRIBUTES_NEW_VERSION = "L’ente selezionato possiede gli attributi certificati richiesti "
            + "dalla nuova versione dell’e-service. Per l’approvazione saranno verificati anche gli altri requisiti di accesso.";
    String ALERT_SELF_WITHOUT_ATTRIBUTES_NEW_VERSION = "Il tuo ente non possiede gli attributi certificati richiesti dalla "
            + "nuova versione dell’e-service. Puoi fare richiesta per un ente che ti ha delegato, se possiede gli attributi richiesti.";

    @XPath(".//button[normalize-space()='" + BTN_UPGRADE_REQUEST + "']")
    Button upgradeRequestButton();

    @XPath(".//h2")
    Label title();

    // Esclude l'avviso: "Il tuo ente ha creato…" compare anche come testo dell'alert
    @XPath(".//*[self::p or self::span][not(ancestor::*[contains(@class, 'MuiAlert-root')])]"
            + "[starts-with(normalize-space(), 'Conferma per procedere') "
            + "or starts-with(normalize-space(), 'Seleziona il tuo ente') "
            + "or starts-with(normalize-space(), 'Seleziona l') "
            + "or starts-with(normalize-space(), 'Seleziona per chi') "
            + "or starts-with(normalize-space(), 'Il tuo ente ha creato')]")
    Label description();

    //----------ENTE FRUITORE (solo per il delegato, autocomplete MUI)---------
    @XPath(".//input[@role='combobox']")
    TextField consumerTenantInput();

    // Freccia dell'autocomplete: nel portale ha aria-label "Open the dropdown menu" (come nel drawer filtri dei template)
    @XPath(".//input[@role='combobox']/following::button[@aria-label='Open the dropdown menu' "
            + "or contains(@class, 'MuiAutocomplete-popupIndicator')][1]")
    Button consumerTenantDropdownButton();

    // Opzioni: listbox renderizzato fuori dal dialog, legato all'input del dialog tramite aria-controls
    String CONSUMER_TENANT_OPTIONS_XPATH = "//*[@id = //div[@role='dialog']//input[@role='combobox']/@aria-controls]"
            + "//*[@role='option']";

    @XPath(CONSUMER_TENANT_OPTIONS_XPATH)
    List<Button> consumerTenantOptions();

    // Prima opzione: elemento singolo, letto con i retry del framework per attendere l'apertura della tendina
    @XPath("(" + CONSUMER_TENANT_OPTIONS_XPATH + ")[1]")
    Label firstConsumerTenantOption();

    // Errore sotto il campo dopo "Conferma" con un ente non valido
    @XPath(".//*[contains(@class, 'MuiFormHelperText-root')]")
    Label consumerTenantError();

    //----------ALERT E AZIONI---------
    @XPath(".//*[contains(@class, 'MuiAlert-root')]")
    Label alert();

    @XPath(".//button[normalize-space()='" + BTN_CANCEL + "']")
    Button cancelButton();

    // Bottone di conferma: "Conferma" oppure "Richiedi fruizione" a seconda della variante del dialog
    @XPath(".//button[normalize-space()='" + BTN_CONFIRM + "' or normalize-space()='" + BTN_REQUEST + "']")
    Button confirmButton();

    // Bottone di conferma della variante aperta dal menu con richieste esistenti
    @XPath(".//button[normalize-space()='" + BTN_REQUEST + "']")
    Button requestButton();

    default void openConsumerTenantOptions() {
        consumerTenantDropdownButton().click();
        firstConsumerTenantOption().read();
    }

    default List<String> consumerTenantOptionNames() {
        openConsumerTenantOptions();
        return consumerTenantOptions().stream().map(Button::read).filter(java.util.Objects::nonNull)
                .map(String::trim).toList();
    }

    /**
     * Seleziona come ente fruitore l'opzione che contiene il nome indicato.
     */
    default void selectConsumerTenant(String tenantName) {
        openConsumerTenantOptions();
        consumerTenantOptions().stream()
                .filter(option -> option.read() != null && option.read().contains(tenantName))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ente fruitore non trovato tra le opzioni: " + tenantName))
                .click();
    }
}
