package it.pagopa.send.web.helpdesk.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.utils.async.PollingUtils;

import java.time.Duration;

/**
 * {@code {baseUrl}/auth-apikey}
 * Pagina "Gestione Autorizzazioni Apikey" del portale Helpdesk ({@code pn-helpdesk-fe}: pages/authApikey/AuthApikeyPage,
 * components/apikey/PaSection e VirtualKeyTable, components/paList, components/Pagination).
 * Richiede il permesso {@code API_KEY_WRITE}.
 * <p>
 * A sinistra "Seleziona una PA": filtro "Nome PA", lista delle PA (10 per pagina) e paginazione. A destra "Virtual
 * Keys": finché non si sceglie una PA c'è solo un avviso, la tabella compare dopo la selezione.
 * <p>
 * Note sul markup, da tenere presenti negli XPath:
 * <ul>
 *     <li>titolo e intestazioni delle sezioni sono {@code Typography} con {@code component="div"}: hanno le classi
 *     {@code MuiTypography-h4}/{@code -h6} ma non sono elementi h4/h6;</li>
 *     <li>"applica filtri" e "rimuovi filtri" non sono testi: sono gli {@code aria-label} delle icone nei due pulsanti
 *     ({@code data-testid} {@code apply-filters} e {@code clear-filters}); "applica filtri" non ha testo visibile;</li>
 *     <li>la lista è vuota finché la ricerca delle PA non risponde, e in quel momento mostra già "Non sono stati
 *     trovati elementi.": prima di leggerla si attende che lo spinner globale sia chiuso;</li>
 *     <li>lo spinner globale è il Backdrop di App.tsx, con l'attributo {@code dataid-test="spinner"} (sic, non
 *     {@code data-testid}); chiuso resta nel DOM con {@code visibility: hidden};</li>
 *     <li>l'avviso di destra nel sorgente va a capo dentro il testo: il testo letto va normalizzato negli spazi.</li>
 * </ul>
 * Testi e stato iniziale sono verificati da {@code WebHelpdeskAuthApikeyContractTest}.
 */
@Url("${url.notifiche.helpdesk.authApikey}")
public interface AuthApikeyPage extends Page {

    String TITLE = "Gestione Autorizzazioni Apikey";
    String PA_SECTION_TITLE = "Seleziona una PA";
    String VIRTUAL_KEYS_SECTION_TITLE = "Virtual Keys";

    Duration LOAD_TIMEOUT = Duration.ofSeconds(30);
    Duration POLL_INTERVAL = Duration.ofMillis(500);

    @XPath("//*[contains(@class,'MuiTypography-h4')]")
    Readable<String> title();

    @XPath("//*[contains(@class,'MuiTypography-h6')]")
    Readable<String> sectionTitles();

    // --- sezione "Seleziona una PA"

    @XPath("//label[@for='Nome PA']")
    Readable<String> paNameLabel();

    @XPath("//input[@id='Nome PA']")
    TextField paNameInput();

    @XPath("//*[@data-testid='apply-filters']")
    Button applyFiltersButton();

    @XPath("//*[@data-testid='clear-filters']")
    Button clearFiltersButton();

    // copy dei pulsanti filtro: aria-label delle icone, verificati per presenza
    @XPath("//*[@data-testid='apply-filters'][.//*[@aria-label='applica filtri']]")
    Label applyFiltersAriaLabel();

    @XPath("//*[@data-testid='clear-filters'][.//*[@aria-label='rimuovi filtri']]")
    Label clearFiltersAriaLabel();

    @XPath("//*[@data-testid='paList']")
    Label paList();

    // voce "Non sono stati trovati elementi.": c'è solo se la lista è vuota
    @XPath("//*[@data-testid='paList']//*[@data-testid='empty-list']")
    Readable<String> emptyListItem();

    @XPath("//*[@data-testid='paList']//*[@data-testid='empty-list']")
    Label emptyListPresence();

    // voci delle PA: ListItemButton, cioè cliccabili
    @XPath("//*[@data-testid='paList']//*[@data-testid='paList-item']")
    Readable<String> paItems();

    @XPath("//*[@data-testid='paList']//*[@data-testid='paList-item'][@role='button']")
    Readable<String> clickablePaItems();

    // --- paginazione della lista PA (l'unica della pagina finché non si sceglie una PA)

    @XPath("//*[@data-testid='pageSelector']//button[@aria-current='true']")
    Readable<String> selectedPage();

    @XPath("//*[@data-testid='pageSelector']//button[@aria-label='pagina 2']")
    Button secondPageButton();

    @XPath("//*[@data-testid='pageSelector']//button[@aria-label='pagina 2']")
    Label secondPagePresence();

    @XPath("//*[@data-testid='pageSelector']//button[@aria-label='Vai alla pagina precedente']")
    Button previousPageButton();

    @XPath("//*[@data-testid='pageSelector']//button[@aria-label='Vai alla pagina successiva']")
    Button nextPageButton();

    // --- sezione "Virtual Keys"

    @XPath("//*[contains(@class,'MuiAlert-standardInfo')]//*[contains(@class,'MuiAlert-message')]")
    Readable<String> virtualKeysInfo();

    // tabella delle Virtual Keys: compare solo dopo la selezione di una PA
    @XPath("//*[@data-testid='vkTable-col-checkbox']")
    Label virtualKeysTable();

    // --- caricamento

    @XPath("//*[@dataid-test='spinner' and contains(@style,'visibility: hidden')]")
    Label spinnerClosed();

    /** Filtra le PA per nome e attende la risposta della ricerca. */
    default void filterByPaName(String paName) {
        paNameInput().fill(paName);
        applyFiltersButton().click();
        waitForPaList();
    }

    /** La lista PA è stabile quando lo spinner globale è chiuso e la lista mostra voci o il messaggio di lista vuota. */
    default void waitForPaList() {
        PollingUtils.pollUntil(
                () -> spinnerClosed().exists() && paList().exists(),
                loaded -> loaded,
                LOAD_TIMEOUT,
                POLL_INTERVAL,
                "Lista delle PA non caricata in Gestione Autorizzazioni Apikey");
    }

    @Override
    default void assertLoaded() {
        waitForPaList();
    }

    /** Spazi e a capo ridotti a un solo spazio: alcuni testi del FE vanno a capo nel sorgente. */
    static String normalizeSpaces(String text) {
        return text == null ? null : text.replaceAll("\\s+", " ").trim();
    }
}
