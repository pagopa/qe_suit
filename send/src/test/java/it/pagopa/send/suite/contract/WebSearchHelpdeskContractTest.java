package it.pagopa.send.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.web.helpdesk.infrastructure.page.HelpdeskSearchPage;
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

import static it.pagopa.send.web.helpdesk.infrastructure.page.HelpdeskSearchPage.withoutRequiredMark;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Contract test della pagina "Ricerca ed Estrazione Dati" del portale Helpdesk ({@code {baseUrl}/search}).
 * Primo censimento del portale.
 * <p>
 * Riferimento: {@code pn-helpdesk-fe} src/pages/search/SearchPage.tsx e src/components/forms/search/SearchForm.tsx,
 * commit {@code 26a2ca0} (invariati su develop {@code 3789f21}); label e opzioni da
 * src/components/formFields/FormFields.tsx.
 * <p>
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
public class WebSearchHelpdeskContractTest {

    private static final String EXTRACTION_TYPE = "Tipo Estrazione";
    private static final String DEFAULT_EXTRACTION_TYPE = "Ottieni EncCF";
    // ordine di MenuItems in FormFields.tsx; "Tipo Estrazione" non ha la voce vuota
    private static final List<String> EXTRACTION_TYPES = List.of(
            "Ottieni EncCF",
            "Ottieni CF",
            "Scarica notifica",
            "Visualizza notifica",
            "Ottieni log completi",
            "Ottieni log di processo",
            "Ottieni log di sessione");
    private static final String TICKET_NUMBER = "Numero Ticket";
    private static final String TAX_ID = "Codice Fiscale";
    private static final List<String> RECIPIENT_TYPES = List.of("Persona Fisica", "Persona Giuridica");
    private static final String RESET_FILTERS = "Resetta filtri";
    private static final String SEARCH = "Ricerca";

    private final WebBrowserContractValidator webContractValidator;
    private final UserProvider userProvider;

    // TODO t : alias dell'operatore helpdesk (utenza Cognito con permesso LOG_EXTRACT_READ), da aggiungere a
    // UserAlias/UserProvider insieme al login del portale in WebLoginGateway
    //private User operator() {return userProvider.resolve(UserAlias.HELPDESK_1);}
    private User operator() {
        return userProvider.resolve(UserAlias.USER_1);
    }

    /**
     * Copy della pagina all'apertura: titolo, label di select e campi, opzioni del radio e testi dei pulsanti.
     */
    @TestFactory
    Stream<DynamicTest> shouldShowSearchPageTexts() {
        return webContractValidator.as(operator())
                .on(HelpdeskSearchPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "testi della pagina all'apertura",
                                page -> {},
                                page -> assertSoftly(softly -> {
                                    softly.assertThat(page.title().read()).as("Titolo").isEqualTo(HelpdeskSearchPage.TITLE);
                                    softly.assertThat(page.extractionTypeLabel().read()).as("Label Tipo Estrazione")
                                            .isEqualTo(EXTRACTION_TYPE);
                                    softly.assertThat(withoutRequiredMark(page.ticketNumberLabel().read())).as("Label Numero Ticket")
                                            .isEqualTo(TICKET_NUMBER);
                                    softly.assertThat(withoutRequiredMark(page.taxIdLabel().read())).as("Label Codice Fiscale")
                                            .isEqualTo(TAX_ID);
                                    softly.assertThat(page.recipientTypeLabels().readAll()).as("Opzioni tipo destinatario")
                                            .containsExactlyElementsOf(RECIPIENT_TYPES);
                                    softly.assertThat(page.resetFiltersButton().read()).as("Pulsante Resetta filtri")
                                            .isEqualTo(RESET_FILTERS);
                                    softly.assertThat(page.searchButton().read()).as("Pulsante Ricerca")
                                            .isEqualTo(SEARCH);
                                })
                        ),

                        new WebScenario<>(
                                "voci della select Tipo Estrazione",
                                page -> page.extractionTypeSelect().click(),
                                page -> assertSoftly(softly ->
                                        softly.assertThat(page.extractionTypeOptions().readAll()).as("Voci Tipo Estrazione")
                                                .containsExactlyElementsOf(EXTRACTION_TYPES))
                        )
                ));
    }

    /**
     * Stato iniziale: "Ottieni EncCF" selezionato, campi vuoti e obbligatori, Persona Fisica selezionata, "Ricerca"
     * disabilitato e "Resetta filtri" abilitato; i campi degli altri tipi di estrazione e la partita IVA della PG non
     * sono nel DOM.
     */
    @TestFactory
    Stream<DynamicTest> shouldShowSearchPageInitialState() {
        return webContractValidator.as(operator())
                .on(HelpdeskSearchPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "stato iniziale del form",
                                page -> {},
                                page -> assertSoftly(softly -> {
                                    softly.assertThat(page.extractionTypeSelect().read()).as("Tipo Estrazione di default")
                                            .isEqualTo(DEFAULT_EXTRACTION_TYPE);
                                    page.ticketNumberInput().readAndAssert(v -> softly.assertThat(v).as("Numero Ticket vuoto").isEmpty());
                                    softly.assertThat(page.ticketNumberRequired().exists()).as("Numero Ticket obbligatorio").isTrue();
                                    page.taxIdInput().readAndAssert(v -> softly.assertThat(v).as("Codice Fiscale vuoto").isEmpty());
                                    softly.assertThat(page.taxIdRequired().exists()).as("Codice Fiscale obbligatorio").isTrue();
                                    softly.assertThat(page.naturalPersonRadio().isSelected()).as("Persona Fisica selezionata").isTrue();
                                    softly.assertThat(page.legalPersonRadio().isSelected()).as("Persona Giuridica non selezionata").isFalse();
                                    softly.assertThat(page.resetFiltersButton().isDisabled()).as("Resetta filtri abilitato").isFalse();
                                    softly.assertThat(page.searchButton().isDisabled()).as("Ricerca disabilitato").isTrue();
                                })
                        ),

                        new WebScenario<>(
                                "campi assenti con Ottieni EncCF e Persona Fisica",
                                page -> {},
                                page -> assertSoftly(softly -> {
                                    softly.assertThat(page.vatNumberInput().exists()).as("Partita IVA (solo PG)").isFalse();
                                    softly.assertThat(page.iunInput().exists()).as("IUN").isFalse();
                                    softly.assertThat(page.personIdInput().exists()).as("Codice Univoco (uid)").isFalse();
                                    softly.assertThat(page.deanonymizationCheckbox().exists()).as("Deanonimizzazione dati").isFalse();
                                    softly.assertThat(page.timeIntervalInputs().exists()).as("Intervallo di date").isFalse();
                                })
                        )
                ));
    }
}
