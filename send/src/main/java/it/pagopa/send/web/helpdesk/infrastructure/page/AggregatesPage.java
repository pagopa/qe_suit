package it.pagopa.send.web.helpdesk.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.infrastructure.suit.component.TextField;
import org.assertj.core.api.Assertions;

import java.util.List;

/**
 * {@code {baseUrl}/aggregates}
 * Pagina "Gestione Aggregazioni ApiKey" dell'Helpdesk: elenco paginato delle aggregazioni, con il filtro per nome e il
 * pulsante "Nuova aggregazione". Il pulsante e la colonna con il cestino compaiono solo all'utente con permesso di
 * scrittura sulle API Key.
 * Testi e stato iniziale sono verificati da {@code WebHelpdeskAggregatesContractTest}.
 */
@Url("${url.notifiche.helpdesk.aggregates}")
public interface AggregatesPage extends Page {

    String TITLE = "Gestione Aggregazioni ApiKey";

    // stile h4, ma reso come div: non c'è un elemento <h4>
    @XPath("//*[contains(@class, 'MuiTypography-h4')]")
    Readable<String> title();

    @XPath("//button[.//*[@data-testid=\"GroupAddIcon\"]]")
    Button newAggregateButton();

    @XPath("//form[.//*[@data-testid=\"apply-filters\"]]//label")
    Readable<String> nameFilterLabel();

    @XPath("//form[.//*[@data-testid=\"apply-filters\"]]//input")
    TextField nameFilter();

    @XPath("//*[@data-testid=\"apply-filters\"]")
    Button applyFiltersButton();

    @XPath("//*[@data-testid=\"clear-filters\"]")
    Button clearFiltersButton();

    @XPath("//table[@aria-label=\"Tabella di item\"]")
    Table aggregatesTable();

    // righe con dati: senza aggregazioni il corpo ha un'unica cella con il messaggio di lista vuota
    @XPath("//table[@aria-label=\"Tabella di item\"]//tbody/tr[not(td[@colspan])]")
    List<AggregateRow> aggregateRows();

    // pulsanti di pagina del paginatore: numeri e frecce
    @XPath("//*[@data-testid=\"pageSelector\"]//button[normalize-space()=\"1\"]")
    Button firstPageButton();

    @XPath("//*[@data-testid=\"pageSelector\"]//button[normalize-space()=\"2\"]")
    List<Button> secondPageButton();

    @XPath("//*[@data-testid=\"pageSelector\"]//button[@aria-label=\"Vai alla pagina precedente\"]")
    Button previousPageButton();

    @XPath("//*[@data-testid=\"pageSelector\"]//button[@aria-label=\"Vai alla pagina successiva\"]")
    Button nextPageButton();

    /**
     * Riga di un'aggregazione: nome, usage plan, data di creazione, data di ultimo aggiornamento e cestino.
     */
    interface AggregateRow extends TableRow {
        // il cestino con la sua icona
        @XPath(".//button[@aria-label=\"Cancella aggregato\" and .//*[@data-testid=\"DeleteIcon\"]]")
        Button deleteButton();
    }

    @Override
    default void assertLoaded() {
        title().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(TITLE));
    }
}
