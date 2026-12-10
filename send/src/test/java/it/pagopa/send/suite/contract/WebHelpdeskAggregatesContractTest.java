package it.pagopa.send.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.TableCell;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.web.helpdesk.infrastructure.page.AggregatesPage;
import it.pagopa.send.web.helpdesk.infrastructure.page.HelpdeskLoginPage;
import it.pagopa.send.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.junit.jupiter.EnabledIf;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Contract test della pagina "Gestione Aggregazioni ApiKey" dell'Helpdesk ({@code {baseUrl}/aggregates}).
 * <p>
 * L'Helpdesk non usa SPID né SelfCare: ogni scenario parte dalla pagina di login, accede con l'utente Cognito dei
 * secrets, che ha il permesso di scrittura sulle API Key, e apre la pagina dalla card della home.
 * <p>
 * Le aggregazioni dipendono dall'ambiente (in hotfix la lista è vuota, in test è popolata e paginata) e il test non ne
 * crea: gli scenari sulla lista vuota, sulle righe e sulla paginazione sono saltati quando l'ambiente non è nello stato
 * che verificano.
 */
@EnabledIf(expression = "${helpdesk.enabled}", loadContext = true)
@SpringBootTest(classes = {
        TestBootApp.class,
        JunitContextConfig.class,
        WebJUnitSuitConfig.class
}, properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebHelpdeskAggregatesContractTest {

    // testi attesi

    private static final String NEW_AGGREGATE = "Nuova aggregazione";
    private static final String NAME_FILTER = "Nome aggregazione";
    // l'ultima colonna, quella del cestino, non ha intestazione
    private static final String[] TABLE_HEADERS = {"Nome aggregazione", "Usage plan", "Data creazione", "Data ultimo aggiornamento", ""};
    private static final String EMPTY_LIST = "Non ci sono elementi da visualizzare";
    // gg/mm/aaaa hh:mm:ss
    private static final String DATE_TIME = "\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}";
    private final WebContractValidator webContractValidator;
    private final CurrentUserSession currentUserSession;
    private final Environment environment;

    /**
     * Titolo, pulsante "Nuova aggregazione", filtro per nome vuoto con "Filtra" abilitato e "rimuovi filtri"
     * disabilitato, intestazioni della tabella (SEND-HD-04-01 ... SEND-HD-04-06).
     */
    @TestFactory
    Stream<DynamicTest> shouldShowAggregatesPage() {
        return onAggregates(Stream.of(
                new WebScenario<>(
                        "titolo e pulsante nuova aggregazione",
                        openAggregates(),
                        login -> {
                            AggregatesPage page = login.aggregates();
                            page.title().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(AggregatesPage.TITLE));
                            page.newAggregateButton().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(NEW_AGGREGATE));
                        }
                ),

                new WebScenario<>(
                        "filtro per nome vuoto, filtra abilitato e rimuovi filtri disabilitato",
                        openAggregates(),
                        login -> {
                            AggregatesPage page = login.aggregates();
                            page.nameFilterLabel().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(NAME_FILTER));
                            page.nameFilter().readAndAssert(h -> Assertions.assertThat(h).isEmpty());
                            Assertions.assertThat(page.applyFiltersButton().isDisabled()).as("filtra disabilitato").isFalse();
                            Assertions.assertThat(page.clearFiltersButton().isDisabled()).as("rimuovi filtri disabilitato").isTrue();
                        }
                ),

                new WebScenario<>(
                        "intestazioni della tabella",
                        openAggregates(),
                        login -> Assertions.assertThat(login.aggregates().aggregatesTable().getColumnHeaders()).containsExactly(TABLE_HEADERS)
                )
        ));
    }

    /**
     * Contenuto della tabella, secondo le aggregazioni dell'ambiente (SEND-HD-04-07 ... SEND-HD-04-10).
     */
    @TestFactory
    Stream<DynamicTest> shouldShowAggregatesTable() {
        return onAggregates(Stream.of(
                new WebScenario<>(
                        "nessuna aggregazione: messaggio di lista vuota",
                        openAggregates(),
                        login -> {
                            AggregatesPage page = login.aggregates();
                            // la lista è vuota anche durante il caricamento o se la chiamata fallisce
                            page.waitUntilAggregatesLoaded();
                            // subito dopo il caricamento: la notifica si chiude dopo 5 secondi
                            Assertions.assertThat(page.errorAlert().exists(FindPolicy.PRESENT))
                                    .as("notifica di errore: la chiamata delle aggregazioni è fallita").isFalse();
                            Assumptions.assumeTrue(page.aggregateRows().isEmpty(), "l'ambiente ha delle aggregazioni");
                            Assertions.assertThat(page.aggregatesTable().readCurrentRows()).containsExactly(List.of(EMPTY_LIST));
                        }
                ),

                new WebScenario<>(
                        "righe valorizzate, date in formato gg/mm/aaaa hh:mm:ss e cestino",
                        openAggregates(),
                        login -> {
                            List<AggregatesPage.AggregateRow> rows = login.aggregates().aggregateRows();
                            Assumptions.assumeFalse(rows.isEmpty(), "l'ambiente non ha aggregazioni");
                            rows.forEach(row -> {
                                List<String> cells = row.cells().stream().map(TableCell::read).toList();
                                Assertions.assertThat(cells.subList(0, 4)).as("nome, usage plan e date").allSatisfy(c -> Assertions.assertThat(c).isNotBlank());
                                Assertions.assertThat(cells.get(2)).as("data creazione").matches(DATE_TIME);
                                Assertions.assertThat(cells.get(3)).as("data ultimo aggiornamento").matches(DATE_TIME);
                                row.deleteButton().assertLoaded();
                            });
                        }
                ),

                new WebScenario<>(
                        "più di 10 aggregazioni: pagina 1 selezionata, pagina 2, prev disabilitato e next abilitato",
                        openAggregates(),
                        login -> {
                            AggregatesPage page = login.aggregates();
                            Assumptions.assumeFalse(page.secondPageButton().isEmpty(), "l'ambiente non ha più di 10 aggregazioni");
                            Assertions.assertThat(page.firstPageButton().isSelected()).as("pagina 1 selezionata").isTrue();
                            Assertions.assertThat(page.secondPageButton().get(0).isDisabled()).as("pagina 2 disabilitata").isFalse();
                            Assertions.assertThat(page.previousPageButton().isDisabled()).as("prev disabilitato").isTrue();
                            Assertions.assertThat(page.nextPageButton().isDisabled()).as("next disabilitato").isFalse();
                        }
                )
        ));
    }

    // browser senza sessione SelfCare: l'Helpdesk ha un suo accesso
    private Stream<DynamicTest> onAggregates(Stream<WebScenario<HelpdeskLoginPage>> scenarios) {
        return webContractValidator.withContext(currentUserSession::clear)
                .on(HelpdeskLoginPage.class)
                .tests(scenarios);
    }

    private Consumer<HelpdeskLoginPage> openAggregates() {
        return login -> {
            String username = environment.getRequiredProperty("helpdesk.username");
            String password = environment.getRequiredProperty("helpdesk.password");
            // credenziali vuote: il login resterebbe sul form senza errori espliciti
            Assertions.assertThat(username).as("helpdesk.username").isNotBlank();
            Assertions.assertThat(password.isBlank()).as("helpdesk.password vuota").isFalse();
            login.login(username, password);
            // la rotta non si apre da una pagina annidata: si passa dalla card della home
            login.aggregatesCard().click();
            login.aggregates().assertLoaded();
        };
    }
}
