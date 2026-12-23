package it.pagopa.send.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.web.helpdesk.infrastructure.page.AuthApikeyPage;
import it.pagopa.send.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.test.context.junit.jupiter.EnabledIf;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

import static it.pagopa.send.web.helpdesk.infrastructure.page.AuthApikeyPage.normalizeSpaces;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Contract test della pagina "Gestione Autorizzazioni Apikey" del portale Helpdesk ({@code {baseUrl}/auth-apikey}).
 * Controlli SEND-HD-06-01 … SEND-HD-06-09.
 * <p>
 * Riferimento: {@code pn-helpdesk-fe} develop {@code 3789f21}: pages/authApikey/AuthApikeyPage.tsx,
 * components/apikey/PaSection.tsx e VirtualKeyTable.tsx, components/paList/PaList*.tsx,
 * components/forms/filterTable/FilterTable.tsx, components/Pagination/Pagination.tsx.
 * <p>
 * La lista delle PA dipende dall'ambiente (vuota in hotfix, popolata e paginata in test):
 * <ul>
 *     <li>la lista vuota (06-05) si ottiene in ogni ambiente filtrando per un nome che non esiste;</li>
 *     <li>la lista popolata e la paginazione (06-06, 06-07) si verificano sulla lista all'apertura, nel ramo che
 *     l'ambiente presenta: se è vuota si verifica che lo sia in modo coerente (nessuna voce, niente pagina 2).</li>
 * </ul>
 * Solo presenza/assenza nel DOM, copy e stato iniziale: layout, colori e font restano fuori.
 * Gira solo negli ambienti in cui l'Helpdesk è configurato ({@code helpdesk.enabled}).
 */
@Tag("helpdesk")
@EnabledIf(expression = "${helpdesk.enabled}", loadContext = true)
@SpringBootTest(classes = {
        TestBootApp.class,
        JunitContextConfig.class,
        WebJUnitSuitConfig.class
}, properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebHelpdeskAuthApikeyContractTest {

    private static final List<String> SECTION_TITLES =
            List.of(AuthApikeyPage.PA_SECTION_TITLE, AuthApikeyPage.VIRTUAL_KEYS_SECTION_TITLE);
    private static final String PA_NAME = "Nome PA";
    private static final String EMPTY_LIST = "Non sono stati trovati elementi.";
    private static final String VIRTUAL_KEYS_INFO =
            "Seleziona un elemento dalla sezione \"Seleziona una PA\" per visualizzare le corrispettive Virtual keys";
    private static final int PAGE_SIZE = 10;
    // nome che nessuna PA ha: la ricerca restituisce una lista vuota in qualunque ambiente
    private static final String UNKNOWN_PA_NAME = "zzz-contract-test-nessuna-pa";

    private final WebBrowserContractValidator webContractValidator;
    private final UserProvider userProvider;

    // TODO t : alias dell'operatore helpdesk (utenza Cognito con permesso API_KEY_WRITE), da aggiungere a
    // UserAlias/UserProvider insieme al login del portale in WebLoginGateway
    //private User operator() {return userProvider.resolve(UserAlias.HELPDESK_1);}
    private User operator() {
        return userProvider.resolve(UserAlias.USER_1);
    }

    /**
     * SEND-HD-06-01, 02, 03, 04, 08, 09: titolo, sezioni, filtro "Nome PA" vuoto, pulsanti filtro con "rimuovi
     * filtri" disabilitato, avviso al posto della tabella delle Virtual Keys.
     */
    @TestFactory
    Stream<DynamicTest> shouldShowAuthApikeyInitialState() {
        return webContractValidator.as(operator())
                .on(AuthApikeyPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "testi e stato iniziale della pagina",
                                page -> {},
                                page -> assertSoftly(softly -> {
                                    // 06-01
                                    softly.assertThat(page.title().read()).as("Titolo").isEqualTo(AuthApikeyPage.TITLE);
                                    // 06-02, 06-08
                                    softly.assertThat(page.sectionTitles().readAll()).as("Titoli delle sezioni")
                                            .containsExactlyElementsOf(SECTION_TITLES);
                                    // 06-03
                                    softly.assertThat(page.paNameLabel().read()).as("Label filtro").isEqualTo(PA_NAME);
                                    page.paNameInput().readAndAssert(v -> softly.assertThat(v).as("Filtro Nome PA vuoto").isEmpty());
                                    // 06-04
                                    softly.assertThat(page.applyFiltersAriaLabel().exists()).as("Pulsante 'applica filtri'").isTrue();
                                    softly.assertThat(page.clearFiltersAriaLabel().exists()).as("Pulsante 'rimuovi filtri'").isTrue();
                                    softly.assertThat(page.applyFiltersButton().isDisabled()).as("'applica filtri' abilitato").isFalse();
                                    softly.assertThat(page.clearFiltersButton().isDisabled()).as("'rimuovi filtri' disabilitato a filtro vuoto").isTrue();
                                    // 06-09
                                    softly.assertThat(normalizeSpaces(page.virtualKeysInfo().read())).as("Avviso Virtual Keys")
                                            .isEqualTo(VIRTUAL_KEYS_INFO);
                                    softly.assertThat(page.virtualKeysTable().exists()).as("Tabella Virtual Keys assente").isFalse();
                                })
                        )
                ));
    }

    /**
     * SEND-HD-06-05: nessuna PA trovata, la lista mostra solo la voce "Non sono stati trovati elementi.".
     */
    @TestFactory
    Stream<DynamicTest> shouldShowEmptyPaList() {
        return webContractValidator.as(operator())
                .on(AuthApikeyPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "lista PA vuota: messaggio di lista vuota",
                                page -> page.filterByPaName(UNKNOWN_PA_NAME),
                                page -> assertSoftly(softly -> {
                                    softly.assertThat(page.emptyListItem().read()).as("Messaggio lista vuota").isEqualTo(EMPTY_LIST);
                                    softly.assertThat(page.paItems().readAll()).as("Voci PA").isEmpty();
                                })
                        )
                ));
    }

    /**
     * SEND-HD-06-06, 07: lista delle PA all'apertura e paginazione, nel ramo che l'ambiente presenta.
     * <ul>
     *     <li>con PA: al massimo 10 voci {@code paList-item} cliccabili, con un nome e senza il messaggio di lista
     *     vuota; se c'è la pagina 2, pagina 1 selezionata, "precedente" disabilitato e "successiva" abilitato;</li>
     *     <li>senza PA: nessuna voce, nessuna pagina 2 e "successiva" disabilitato.</li>
     * </ul>
     */
    @TestFactory
    Stream<DynamicTest> shouldShowPaListAndPagination() {
        return webContractValidator.as(operator())
                .on(AuthApikeyPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "lista PA all'apertura e paginazione",
                                page -> {},
                                page -> assertSoftly(softly -> {
                                    List<String> items = page.paItems().readAll();
                                    boolean secondPage = page.secondPagePresence().exists();
                                    if (items.isEmpty()) {
                                        softly.assertThat(page.emptyListItem().read()).as("Messaggio lista vuota").isEqualTo(EMPTY_LIST);
                                        softly.assertThat(secondPage).as("Pagina 2 con lista vuota").isFalse();
                                        softly.assertThat(page.nextPageButton().isDisabled()).as("'successiva' con lista vuota").isTrue();
                                        return;
                                    }
                                    // 06-06
                                    softly.assertThat(items).as("Voci PA in prima pagina").hasSizeLessThanOrEqualTo(PAGE_SIZE)
                                            .allSatisfy(name -> softly.assertThat(name).as("Nome PA").isNotBlank().isNotEqualTo(EMPTY_LIST));
                                    softly.assertThat(page.clickablePaItems().readAll()).as("Voci PA cliccabili").hasSameSizeAs(items);
                                    softly.assertThat(page.emptyListPresence().exists()).as("Messaggio lista vuota con PA").isFalse();
                                    // 06-07
                                    if (secondPage) {
                                        softly.assertThat(items).as("Prima pagina piena").hasSize(PAGE_SIZE);
                                        softly.assertThat(page.selectedPage().read()).as("Pagina selezionata").isEqualTo("1");
                                        softly.assertThat(page.secondPageButton().isDisabled()).as("Pagina 2 cliccabile").isFalse();
                                        softly.assertThat(page.previousPageButton().isDisabled()).as("'precedente' disabilitato").isTrue();
                                        softly.assertThat(page.nextPageButton().isDisabled()).as("'successiva' abilitato").isFalse();
                                    } else {
                                        softly.assertThat(page.nextPageButton().isDisabled()).as("'successiva' senza pagina 2").isTrue();
                                    }
                                })
                        )
                ));
    }
}
