package it.pagopa.send.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.web.helpdesk.infrastructure.page.HelpdeskLoginPage;
import it.pagopa.send.web.helpdesk.infrastructure.page.HomePage;
import it.pagopa.send.web.helpdesk.infrastructure.page.HomePage.HomeCard;
import it.pagopa.send.web.helpdesk.infrastructure.page.component.HelpdeskHeader;
import it.pagopa.send.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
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
 * Contract test della home dell'Helpdesk ({@code {baseUrl}/}).
 * <p>
 * L'Helpdesk non usa SPID né SelfCare: ogni scenario parte dalla pagina di login e accede con l'utente Cognito dei
 * secrets, che ha accesso a tutte le funzionalità, quindi la home mostra tutte e 6 le card.
 */
@EnabledIf(expression = "${helpdesk.enabled}", loadContext = true)
@SpringBootTest(classes = {
        TestBootApp.class,
        JunitContextConfig.class,
        WebJUnitSuitConfig.class
}, properties = "spring.profiles.include=junit")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebHelpdeskHomeContractTest {

    // testi attesi

    private static final String LOGO = "PagoPA S.p.A.";
    private static final String RICERCA_ED_ESTRAZIONE_DATI = "Ricerca ed estrazione dati";
    private static final String MONITORAGGIO_PIATTAFORMA_NOTIFICHE = "Monitoraggio Piattaforma Notifiche";
    private static final String GESTIONE_GARE = "Gestione gare";
    private static final String GESTIONE_AGGREGAZIONI_API_KEY = "Gestione Aggregazioni ApiKey";
    private static final String TRASFERIMENTO_PA = "Trasferimento di PA";
    private static final String GESTIONE_AUTORIZZAZIONI_API_KEY = "Gestione Autorizzazioni ApiKey";
    // le card nell'ordine in cui la home le mostra
    private static final List<String> CARD_TITLES = List.of(RICERCA_ED_ESTRAZIONE_DATI, MONITORAGGIO_PIATTAFORMA_NOTIFICHE,
            GESTIONE_GARE, GESTIONE_AGGREGAZIONI_API_KEY, TRASFERIMENTO_PA, GESTIONE_AUTORIZZAZIONI_API_KEY);

    private final WebContractValidator webContractValidator;
    private final CurrentUserSession currentUserSession;
    private final Environment environment;

    /**
     * AppBar, numero delle card e titolo e freccia di ciascuna card (SEND-HD-07-01 ... SEND-HD-07-08).
     */
    @TestFactory
    Stream<DynamicTest> shouldShowHomePage() {
        return onHome(Stream.of(
                new WebScenario<>(
                        "header: menu, logo PagoPA S.p.A., profilo e logout",
                        openHome(),
                        login -> {
                            HelpdeskHeader header = login.home().header();
                            header.menuButton().assertLoaded();
                            header.logo().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(LOGO));
                            header.profileButton().assertLoaded();
                            header.logoutButton().assertLoaded();
                        }
                ),

                new WebScenario<>(
                        "6 card di navigazione, ciascuna con titolo e freccia",
                        openHome(),
                        login -> {
                            List<HomeCard> cards = login.home().cards();
                            Assertions.assertThat(cards).as("card della home").hasSize(CARD_TITLES.size());
                            Assertions.assertThat(cards.stream().map(card -> card.title().read()).toList()).containsExactlyElementsOf(CARD_TITLES);
                            cards.forEach(card -> Assertions.assertThat(card.arrow().exists(FindPolicy.PRESENT)).as("freccia della card").isTrue());
                        }
                ),

                new WebScenario<>(
                        "card per funzionalità: titolo corretto e freccia presente",
                        openHome(),
                        login -> {
                            HomePage home = login.home();
                            assertCard(home.ricercaEdEstrazioneDati(), RICERCA_ED_ESTRAZIONE_DATI);
                            assertCard(home.monitoraggioPiattaformaNotifiche(), MONITORAGGIO_PIATTAFORMA_NOTIFICHE);
                            assertCard(home.gestioneGare(), GESTIONE_GARE);
                            assertCard(home.gestioneAggregazioniApiKey(), GESTIONE_AGGREGAZIONI_API_KEY);
                            assertCard(home.trasferimentoPa(), TRASFERIMENTO_PA);
                            assertCard(home.gestioneAutorizzazioniApiKey(), GESTIONE_AUTORIZZAZIONI_API_KEY);
                        }
                )
        ));
    }

    // browser senza sessione SelfCare: l'Helpdesk ha un suo accesso
    private Stream<DynamicTest> onHome(Stream<WebScenario<HelpdeskLoginPage>> scenarios) {
        return webContractValidator.withContext(currentUserSession::clear)
                .on(HelpdeskLoginPage.class)
                .tests(scenarios);
    }

    private Consumer<HelpdeskLoginPage> openHome() {
        return login -> {
            String username = environment.getRequiredProperty("helpdesk.username");
            String password = environment.getRequiredProperty("helpdesk.password");
            // credenziali vuote: il login resterebbe sul form senza errori espliciti
            Assertions.assertThat(username).as("helpdesk.username").isNotBlank();
            Assertions.assertThat(password.isBlank()).as("helpdesk.password vuota").isFalse();
            login.login(username, password);
            login.home().assertLoaded();
        };
    }

    private static void assertCard(HomeCard card, String title) {
        card.title().readAndAssert(h -> Assertions.assertThat(h).as("titolo della card").isEqualTo(title));
        Assertions.assertThat(card.arrow().exists(FindPolicy.PRESENT)).as("freccia della card " + title).isTrue();
    }
}
