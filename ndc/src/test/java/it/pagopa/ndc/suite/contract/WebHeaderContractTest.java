package it.pagopa.ndc.suite.contract;

import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.ndc.NdcTestBootApp;
import it.pagopa.ndc.web.catalog.CatalogPage;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;

@SpringBootTest(classes = {NdcTestBootApp.class, WebContractTestConfig.class})
@ActiveProfiles("local")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebHeaderContractTest {

    private static final String TITLE = "Schema";
    private static final String SUBTITLE = "Il catalogo nazionale della semantica dei dati";

    private final WebContractValidator webContractValidator;

    @TestFactory
    Stream<DynamicTest> shouldDisplayHeaderCorrectly() {
        return webContractValidator.withContext(() -> {})
                .on(CatalogPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "Header: contenuti e navigazione del catalogo",
                        page -> {},
                        page -> {
                            var header = page.header();

                            Assertions.assertThat(header.title().read())
                                    .as("titolo")
                                    .isEqualTo(TITLE);
                            Assertions.assertThat(header.subtitle().read())
                                    .as("sottotitolo")
                                    .isEqualTo(SUBTITLE);
                            Assertions.assertThat(header.topBar().get())
                                    .as("top bar")
                                    .isPresent();
                            Assertions.assertThat(header.headerNavSection().leftNavBarMenu().get())
                                    .as("navigazione principale")
                                    .isPresent();
                            Assertions.assertThat(header.headerNavSection().rightNavBarMenu().get())
                                    .as("navigazione secondaria")
                                    .isPresent();
                            //TODO: Add assertions for TopBar, Menu voices and other header elements
                        }
                )));
    }
}
