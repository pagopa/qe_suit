package it.pagopa.send.web.helpdesk.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.RadioButton;
import it.pagopa.infrastructure.suit.component.TextField;
import org.assertj.core.api.Assertions;

/**
 * {@code {baseUrl}/search}
 * Pagina "Ricerca ed Estrazione Dati" del portale Helpdesk ({@code pn-helpdesk-fe}: SearchPage + SearchForm).
 * <p>
 * Il form cambia campi in base al "Tipo Estrazione"; all'apertura vale "Ottieni EncCF", con "Numero Ticket",
 * "Codice Fiscale" e la scelta Persona Fisica / Persona Giuridica.
 * <p>
 * Note sul markup, da tenere presenti negli XPath:
 * <ul>
 *     <li>la pagina non ha un {@code main}: il titolo è l'h4 che precede il form;</li>
 *     <li>{@code id="Tipo Estrazione"} sta sia sulla label sia sulla select: il valore si legge dal combobox sotto
 *     {@code data-testid="select-Tipo Estrazione"};</li>
 *     <li>gli input hanno come id la label; "Codice Fiscale" è l'id sia del codice fiscale PF (maxlength 16) sia
 *     della partita IVA PG (maxlength 11), che non sono mai presenti insieme;</li>
 *     <li>i campi obbligatori hanno l'asterisco nella label;</li>
 *     <li>il gruppo dei radio non ha label: "Tipo personale" è dichiarato nel FE ma non renderizzato.</li>
 * </ul>
 * Testi e stato iniziale sono verificati da {@code WebSearchHelpdeskContractTest}.
 */
@Url("${url.notifiche.helpdesk.search}")
public interface HelpdeskSearchPage extends Page {

    String TITLE = "Ricerca ed Estrazione Dati";

    @XPath("//form/preceding::h4[1]")
    Readable<String> title();

    // --- Tipo Estrazione

    @XPath("//label[@id='Tipo Estrazione']")
    Readable<String> extractionTypeLabel();

    // valore mostrato dalla select; click apre il menu
    @XPath("//*[@data-testid='select-Tipo Estrazione']//*[@role='combobox']")
    Button extractionTypeSelect();

    // voci del menu aperto: il menu è un popover fuori dal form
    @XPath("//ul[@role='listbox']//*[@role='option']")
    Readable<String> extractionTypeOptions();

    // --- campi di "Ottieni EncCF"

    @XPath("//label[@for='Numero Ticket']")
    Readable<String> ticketNumberLabel();

    @XPath("//input[@id='Numero Ticket']")
    TextField ticketNumberInput();

    @XPath("//input[@id='Numero Ticket' and @required]")
    Label ticketNumberRequired();

    @XPath("//label[@for='Codice Fiscale']")
    Readable<String> taxIdLabel();

    // codice fiscale PF: lo stesso id della partita IVA, distinto dalla lunghezza massima
    @XPath("//input[@id='Codice Fiscale' and @maxlength='16']")
    TextField taxIdInput();

    @XPath("//input[@id='Codice Fiscale' and @maxlength='16' and @required]")
    Label taxIdRequired();

    @XPath("//form//*[@role='radiogroup']//label")
    Readable<String> recipientTypeLabels();

    @XPath("//form//*[@role='radiogroup']//label[.//input[@type='radio' and @value='PF']]")
    RadioButton naturalPersonRadio();

    @XPath("//form//*[@role='radiogroup']//label[.//input[@type='radio' and @value='PG']]")
    RadioButton legalPersonRadio();

    // --- pulsanti

    @XPath("//*[@id='resetFilter']")
    Button resetFiltersButton();

    @XPath("//*[@id='ricerca']")
    Button searchButton();

    // --- campi che con "Ottieni EncCF" e Persona Fisica non devono essere nel DOM.
    // Label.exists() legge il DOM senza attendere il timeout del framework.

    @XPath("//input[@id='Codice Fiscale' and @maxlength='11']")
    Label vatNumberInput();

    @XPath("//input[@id='IUN']")
    Label iunInput();

    @XPath("//input[@id='Codice Univoco (uid)']")
    Label personIdInput();

    @XPath("//form//label[normalize-space()='Deanonimizzazione dati']")
    Label deanonymizationCheckbox();

    // date range picker di "Time interval": etichette "Dal" / "Al"
    @XPath("//form//label[normalize-space()='Dal' or normalize-space()='Al']")
    Label timeIntervalInputs();

    /** Label senza l'asterisco dei campi obbligatori (MUI lo separa con uno spazio sottile). */
    static String withoutRequiredMark(String label) {
        return label.replaceAll("[\\s\\u2009]*\\*$", "");
    }

    /**
     * La pagina è caricata quando la select mostra un tipo di estrazione: i campi del form sono calcolati dopo il
     * primo render. Il titolo non si usa qui perché è oggetto del contract test.
     */
    @Override
    default void assertLoaded() {
        extractionTypeSelect().readAndAssert(v -> Assertions.assertThat(v).isNotBlank());
    }
}
