package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.component.PurposeTemplateCatalogCard;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.page.ConsumerPurposeTemplateCatalogPage;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        },
        properties = {
                "channel.web.browser=chrome",
                "channel.web.headless=true"
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebConsumerPurposeTemplateCatalogPageContractTest {

    private static final String EXPECTED_BREADCRUMBS_PATH = "Fruizione/Tutti i template finalità";
    private static final String EXPECTED_TITLE = "Tutti i template di finalità";
    private static final String EXPECTED_DESCRIPTION =
            "Qui trovi i template di finalità creati e condivisi da tutti gli enti: usali per creare una finalità che include un’analisi del rischio precompilata.";
    private static final Pattern RESULTS_COUNT_PATTERN = Pattern.compile("^(\\d+) risultati$");

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    /**
     * Verifies that the consumer purpose template catalog page shows the expected
     * breadcrumbs, title, description, and filter labels for the tenant administrator.
     */
    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerPurposeTemplateCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template catalog page shows the expected content and filters",
                                purposeTemplateCatalogPage -> {
                                },
                                purposeTemplateCatalogPage -> {

                                    purposeTemplateCatalogPage.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(purposeTemplateCatalogPage.breadcrumbs().items().stream().map(it.frontend.e2e.framework.core.capability.core.Readable::read).toList())
                                            .as("Breadcrumbs should be present and in the correct order")
                                            .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
                                    String pageTitle = purposeTemplateCatalogPage.getTitle();
                                    Assertions.assertThat(pageTitle).as("The page title must be correct").isEqualTo("Tutti i template di finalità");
                                    String pageDescription = purposeTemplateCatalogPage.getDescription();
                                    Assertions.assertThat(pageDescription).as("The page description must be corrected").isEqualTo("Qui trovi i template di finalità creati e condivisi da tutti gli enti: usali per creare una finalità che include un’analisi del rischio precompilata.");


                                    purposeTemplateCatalogPage.nameFilter().label().readAndAssert("Cerca per nome");
                                    purposeTemplateCatalogPage.creatorFilter().label().readAndAssert("Ente realizzatore");
                                    purposeTemplateCatalogPage.eServiceFilter().label().readAndAssert("Cerca per e-service");
                                    purposeTemplateCatalogPage.targetTenantKindFilter().label().readAndAssert("Ente destinatario");
                                }
                        )
                ));
    }

    /**
     * Validates the full web contract of the consumer purpose template catalog page:
     * breadcrumbs, header copies, filters and dropdown options, results bar, pagination/page-size,
     * card rendering for a published purpose template, empty state and filter reset.
     */
    @TestFactory
    Stream<DynamicTest> shouldValidateConsumerPurposeTemplateCatalogPageContract() {
        EService eService = interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.PAGO_PA, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        interopJourney
                .withConsumer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .linkAgreement(eService, AgreementState.ACTIVE);

        PurposeTemplate purposeTemplate = interopJourney
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createPurposeTemplate(Tenant.COMUNE_DI_MILANO, PurposeTemplateState.PUBLISHED)
                .get(PurposeTemplate.class);

        return webContractValidator
                .as(
                        User.getTenantAdmin(Tenant.COMUNE_DI_MILANO),
                        Tenant.COMUNE_DI_MILANO
                )
                .on(ConsumerPurposeTemplateCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Consumer purpose template catalog page validates copies, filters, cards, empty state and pagination",
                                page -> {
                                },
                                page -> assertSoftly(softly -> {
                                    // Fase 1 — Header & Navigazione (NAV-01, NAV-02, HDR-01, HDR-02)
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    softly.assertThat(page.breadcrumbs().items().stream()
                                                    .map(it.frontend.e2e.framework.core.capability.core.Readable::read)
                                                    .toList())
                                            .as("NAV-02: Breadcrumbs items in order")
                                            .containsExactly("Fruizione", "Tutti i template finalità");
                                    softly.assertThat(page.title().read())
                                            .as("HDR-01: Page title")
                                            .isEqualTo(EXPECTED_TITLE);
                                    softly.assertThat(page.description().read())
                                            .as("HDR-02: Page description")
                                            .isEqualTo(EXPECTED_DESCRIPTION);

                                    // Fase 2 — Filtri, Label (via TextField), Bottone Cerca e Barra Risultati (FLT-01..FLT-08)
                                    softly.assertThat(page.nameFilter().getLabelText())
                                            .as("FLT-01: Name filter label")
                                            .isEqualTo("Cerca per nome");
                                    softly.assertThat(page.nameFilter().read())
                                            .as("FLT-01: Name filter initial value")
                                            .isEmpty();

                                    softly.assertThat(page.creatorFilter().getLabelText())
                                            .as("FLT-02: Creator filter label")
                                            .isEqualTo("Ente realizzatore");
                                    softly.assertThat(page.creatorFilter().read())
                                            .as("FLT-02: Creator filter initial value")
                                            .isEmpty();

                                    softly.assertThat(page.eServiceFilter().getLabelText())
                                            .as("FLT-03: E-Service filter label")
                                            .isEqualTo("Cerca per e-service");
                                    softly.assertThat(page.eServiceFilter().read())
                                            .as("FLT-03: E-Service filter initial value")
                                            .isEmpty();

                                    softly.assertThat(page.targetTenantKindFilter().getLabelText())
                                            .as("FLT-04: Target tenant kind filter label")
                                            .isEqualTo("Ente destinatario");
                                    softly.assertThat(page.targetTenantKindFilter().read())
                                            .as("FLT-04: Target tenant kind filter initial value")
                                            .isEmpty();

                                    page.targetTenantKindTrigger().click();
                                    List<String> targetTenantKindOptions = PollingUtils.pollUntil(
                                            () -> page.targetTenantKindOptions().stream()
                                                    .map(Label::read)
                                                    .toList(),
                                            options -> !options.isEmpty(),
                                            "Target tenant kind dropdown options did not open"
                                    );
                                    softly.assertThat(targetTenantKindOptions)
                                            .as("FLT-05: Target tenant kind dropdown options")
                                            .contains(
                                                    "Pubbliche Amministrazioni",
                                                    "Gestori di pubblici servizi, Società a controllo pubblico, Privati"
                                            );
                                    closeTargetTenantKindDropdownIfExpanded(page);

                                    softly.assertThat(page.searchButton().exists())
                                            .as("FLT-06: Search button present")
                                            .isTrue();
                                    softly.assertThat(page.searchButton().isDisabled())
                                            .as("FLT-06: Search button enabled")
                                            .isFalse();
                                    softly.assertThat(page.searchButton().read())
                                            .as("FLT-06: Search button copy")
                                            .isEqualTo("Cerca");

                                    String initialResultsCount = PollingUtils.pollUntil(
                                            () -> page.resultsCountLabel().exists() ? page.resultsCountLabel().read().trim() : "",
                                            text -> RESULTS_COUNT_PATTERN.matcher(text).matches(),
                                            "Results count label did not render with expected '<N> risultati' format"
                                    );
                                    Matcher resultsMatcher = RESULTS_COUNT_PATTERN.matcher(initialResultsCount);
                                    softly.assertThat(resultsMatcher.matches())
                                            .as("FLT-07: Results count matches '<N> risultati'")
                                            .isTrue();
                                    if (resultsMatcher.matches()) {
                                        softly.assertThat(Integer.parseInt(resultsMatcher.group(1)))
                                                .as("FLT-07: Results count >= 1")
                                                .isGreaterThanOrEqualTo(1);
                                    }

                                    softly.assertThat(page.resetFiltersButton().exists())
                                            .as("FLT-08: Reset filters button absent when no filter is active")
                                            .isFalse();

                                    // Fase 3 — Paginazione e PageSize in stato popolato (PAG-01, PAG-02)
                                    softly.assertThat(page.rowsPerPageSelector().exists())
                                            .as("PAG-01: Rows per page selector present")
                                            .isTrue();
                                    softly.assertThat(page.rowsPerPageSelector().getSelectedSize())
                                            .as("PAG-01: Rows per page initial selected size")
                                            .isEqualTo(6);
                                    softly.assertThat(page.rowsPerPageSelector().getSizeValues())
                                            .as("PAG-01: Rows per page available options")
                                            .containsExactly(6, 9, 12, 15, 18, 21);
                                    page.rowsPerPageSelector().setSize(6);

                                    if (Integer.parseInt(resultsMatcher.group(1)) > 6) {
                                        softly.assertThat(page.pagination().exists())
                                                .as("PAG-02: Pagination present when more than 6 results exist")
                                                .isTrue();
                                    } else {
                                        softly.assertThat(page.pagination().exists())
                                                .as("PAG-02: Pagination absent when all results fit on one page")
                                                .isFalse();
                                    }

                                    // Fase 4 — Filtro sul Purpose Template creato & Verifica Card (GRD-01, CRD-01..CRD-06, FLT-09)
                                    page.nameFilter().fill(purposeTemplate.getTitle());
                                    page.searchButton().click();

                                    PurposeTemplateCatalogCard matchingCard = PollingUtils.pollUntil(
                                                    () -> findCardByTitle(page, purposeTemplate.getTitle()),
                                                    Optional::isPresent,
                                                    "PurposeTemplate card with title '" + purposeTemplate.getTitle() + "' did not appear after filtering"
                                            )
                                            .orElseThrow();

                                    softly.assertThat(page.resetFiltersButton().exists())
                                            .as("FLT-09: Reset filters button present when filter is active")
                                            .isTrue();
                                    softly.assertThat(page.resetFiltersButton().read())
                                            .as("FLT-09: Reset filters button copy")
                                            .isEqualTo("Cancella tutto");

                                    softly.assertThat(matchingCard.targetTenantKind().read())
                                            .as("CRD-01: Card target tenant kind header")
                                            .isEqualTo("Per Pubbliche Amministrazioni");
                                    softly.assertThat(matchingCard.title().read())
                                            .as("CRD-02: Card title")
                                            .isEqualTo(purposeTemplate.getTitle());
                                    softly.assertThat(matchingCard.description().read())
                                            .as("CRD-03: Card description")
                                            .isEqualTo(purposeTemplate.getDescription());
                                    softly.assertThat(matchingCard.creatorAvatar().exists())
                                            .as("CRD-04: Card creator avatar present")
                                            .isTrue();
                                    softly.assertThat(matchingCard.creatorName().read())
                                            .as("CRD-05: Card creator name")
                                            .isNotBlank()
                                            .containsIgnoringCase("Comune di Milano");
                                    softly.assertThat(matchingCard.inspectLink().exists())
                                            .as("CRD-06: Card inspect link present")
                                            .isTrue();
                                    softly.assertThat(matchingCard.inspectLink().read())
                                            .as("CRD-06: Card inspect link copy")
                                            .isEqualTo("Visualizza");
                                    softly.assertThat(matchingCard.inspectLink().getHref())
                                            .as("CRD-06: Card inspect link href")
                                            .endsWith("/fruizione/catalogo-template-finalita/" + purposeTemplate.getId());

                                    // Fase 5 — Stato Empty (noDataLabel) & Reset Filtri (GRD-02, FLT-09, PAG-02)
                                    page.nameFilter().fill("no-result-" + UUID.randomUUID());
                                    page.searchButton().click();

                                    PollingUtils.pollUntil(
                                            () -> page.noResultsAlert().exists(),
                                            exists -> exists,
                                            "No results alert did not appear for non-matching query"
                                    );

                                    softly.assertThat(page.noResultsAlert().isInfo())
                                            .as("GRD-02: No results alert severity is info")
                                            .isTrue();
                                    softly.assertThat(page.noResultsAlert().message().read())
                                            .as("GRD-02: No results alert message copy")
                                            .isEqualTo("Questa ricerca non ha prodotto risultati");
                                    softly.assertThat(page.resultsCountLabel().read().trim())
                                            .as("GRD-02: Results count is '0 risultati' in empty state")
                                            .isEqualTo("0 risultati");
                                    softly.assertThat(page.pagination().exists())
                                            .as("PAG-02: Pagination absent in empty state")
                                            .isFalse();
                                    softly.assertThat(page.resetFiltersButton().exists())
                                            .as("FLT-09: Reset filters button present in empty state")
                                            .isTrue();

                                    page.resetFiltersButton().click();
                                    PollingUtils.pollUntil(
                                            () -> page.nameFilter().read().isEmpty() && !page.catalogCards().isEmpty(),
                                            reset -> reset,
                                            "Reset filters did not clear name filter and repopulate catalog cards"
                                    );
                                    softly.assertThat(page.nameFilter().read())
                                            .as("FLT-09: Name filter cleared after reset")
                                            .isEmpty();
                                    softly.assertThat(page.catalogCards())
                                            .as("FLT-09: Catalog cards repopulated after reset")
                                            .isNotEmpty();
                                })
                        )
                ));
    }

    private Optional<PurposeTemplateCatalogCard> findCardByTitle(
            ConsumerPurposeTemplateCatalogPage page,
            String expectedTitle
    ) {
        return page.catalogCards().stream()
                .filter(card -> expectedTitle.equals(card.title().read()))
                .findFirst();
    }

    private void closeTargetTenantKindDropdownIfExpanded(ConsumerPurposeTemplateCatalogPage page) {
        boolean expanded = page.targetTenantKindFilter().get(FindPolicy.PRESENT)
                .map(WebPresentationElement::getAttributes)
                .map(attrs -> "true".equals(attrs.get("aria-expanded")))
                .orElse(false);
        if (expanded) {
            page.pageHeaderArea().click();
        }
    }
}
