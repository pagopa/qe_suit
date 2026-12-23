package it.pagopa.ndc.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.ndc.TestBootApp;
import it.pagopa.ndc.web.catalog.CatalogPage;
import it.pagopa.ndc.web.infrastructure.suit.component.FeedbackSection;
import it.pagopa.ndc.web.infrastructure.suit.component.Footer;
import it.pagopa.ndc.web.infrastructure.suit.component.FooterMenu;
import it.pagopa.ndc.web.infrastructure.suit.component.ProjectInformationSection;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@SpringBootTest(classes = {TestBootApp.class, WebContractTestConfig.class})
@ActiveProfiles("local")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebFooterContractTest {

    private static final String DESCRIPTION = "Schema è il catalogo delle risorse semantiche condivise per l'interoperabilità, "
            + "a disposizione di enti pubblici e privati che scambiano e pubblicano dati. "
            + "Il progetto nasce dalla collaborazione tra Dipartimento per la trasformazione digitale, Istat, "
            + "Istituto di Scienze e Tecnologie della Cognizione del Consiglio Nazionale delle Ricerche e AgID. "
            + "Il codice sorgente è aperto al pubblico e i contributi sono benvenuti. Consulta il codice sorgente";

    private static final Set<String> EXPLORE_LINKS = Set.of(
            "Catalogo",
            "Il progetto",
            "I numeri del catalogo",
            "Eventi e Novità"
    );
    private static final Set<String> RESOURCE_LINKS = Set.of(
            "Strumenti",
            "Formazione",
            "Guida al catalogo"
    );
    private static final Set<String> HELP_LINKS = Set.of(
            "Domande frequenti",
            "Contatti"
    );
    private static final String FEEDBACK_TITLE = "Questa pagina ti è stata utile?";
    private static final String FEEDBACK_DESCRIPTION =
            "Utilizza uno dei canali a disposizione per chiedere chiarimenti";
    private static final Set<String> FEEDBACK_OPTIONS = Set.of("Sì", "No");
    private static final String THANK_YOU_MESSAGE = "Grazie del feedback!";
    private static final String DETAILS_DESCRIPTION =
            "La tua opinione per noi è importante: aiutaci a offrirti i contenuti di cui hai bisogno.";
    private static final String REASON_QUESTION = "Che cosa non ti ha soddisfatto?";
    private static final List<String> REASON_OPTIONS = List.of(
            "Non ho trovato l'informazione che cercavo",
            "Le informazioni non sono chiare",
            "La pagina non è facile da trovare"
    );
    private static final List<String> PROJECT_INFORMATION_TITLES = List.of(
            "Finanziato da",
            "progetto di",
            "progetto di"
    );

    private final WebContractValidator webContractValidator;

    @TestFactory
    Stream<DynamicTest> shouldDisplayFooterCorrectly() {
        return webContractValidator.withContext(() -> {})
                .on(CatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Footer: sezioni e link",
                        page -> {},
                        page -> assertFooter(page.footer())
                )));
    }

    private static void assertFooter(Footer footer) {
        assertDescription(footer);
        assertFooterMenu(footer);
        assertFeedbackSection(footer);
        assertProjectInformationSection(footer);
    }

    private static void assertDescription(Footer footer) {
        Assertions.assertThat(footer.description().get())
                .as("Footer description should be present")
                .isPresent();
        Assertions.assertThat(footer.description().read().replaceAll("\\s+", " ").trim())
                .as("Footer description text")
                .isEqualTo(DESCRIPTION);
    }

    private static void assertFooterMenu(Footer footer) {
        assertMenu(footer.menu("ESPLORA"), "ESPLORA", EXPLORE_LINKS);
        assertMenu(footer.menu("RISORSE"), "RISORSE", RESOURCE_LINKS);
        assertMenu(footer.menu("CHIEDI AIUTO"), "CHIEDI AIUTO", HELP_LINKS);
    }

    private static void assertFeedbackSection(Footer footer) {
        FeedbackSection feedback = footer.feedbackSection();
        Assertions.assertThat(feedback.get())
                .as("Feedback section should be present")
                .isPresent();
        Assertions.assertThat(feedback.title().read())
                .as("Feedback question")
                .isEqualTo(FEEDBACK_TITLE);
        Assertions.assertThat(feedback.description().read())
                .as("Feedback description")
                .isEqualTo(FEEDBACK_DESCRIPTION);
        Assertions.assertThat(Set.of(feedback.yesOption().getLabel(), feedback.noOption().getLabel()))
                .as("Feedback options")
                .isEqualTo(FEEDBACK_OPTIONS);

        feedback.yesOption().click();
        Assertions.assertThat(feedback.successMessage().get())
                .as("Success feedback message should be present")
                .isPresent();
        Assertions.assertThat(feedback.successMessage().isSuccess())
                .as("Feedback message should use the success style")
                .isTrue();
        Assertions.assertThat(feedback.successMessage().message().read())
                .as("Success feedback message text")
                .isEqualTo(THANK_YOU_MESSAGE);

        feedback.noOption().click();
        var details = feedback.details();
        Assertions.assertThat(details.get(Gettable.FindPolicy.VISIBLE))
                .as("Details should become visible after selecting No")
                .isPresent();
        Assertions.assertThat(details.description().read().replaceAll("\\s+", " ").trim())
                .as("Feedback details description")
                .isEqualTo(DETAILS_DESCRIPTION);
        Assertions.assertThat(details.reasonQuestion().read())
                .as("Feedback reason question")
                .isEqualTo(REASON_QUESTION);
        Assertions.assertThat(details.reasonOptions())
                .as("Feedback reason choices")
                .extracting(Label::read)
                .containsExactlyElementsOf(REASON_OPTIONS);
        Assertions.assertThat(details.submitButton().get())
                .as("Feedback submit button should be present")
                .isPresent()
                .get()
                .extracting(element -> element.getAttributes().get("value"))
                .isEqualTo("Invia");
    }

    private static void assertProjectInformationSection(Footer footer) {
        ProjectInformationSection projectInformation = footer.projectInformationSection();
        Assertions.assertThat(projectInformation.get())
                .as("Project information section should be present")
                .isPresent();
        var partners = projectInformation.partners();
        Assertions.assertThat(partners)
                .as("Project information partner groups")
                .extracting(partner -> partner.title().read())
                .containsExactlyElementsOf(PROJECT_INFORMATION_TITLES);
        Assertions.assertThat(partners)
                .as("Project information partner logos")
                .allSatisfy(partner -> Assertions.assertThat(partner.link().get()).isPresent());
    }

    private static void assertMenu(FooterMenu menu, String expectedTitle, Set<String> expectedLinks) {
        Assertions.assertThat(menu.title().read())
                .as("Footer menu title")
                .isEqualTo(expectedTitle);
        Assertions.assertThat(menu.links())
                .as("Links in footer menu %s", expectedTitle)
                .extracting(Link::read)
                .containsExactlyInAnyOrderElementsOf(expectedLinks);
    }
}
