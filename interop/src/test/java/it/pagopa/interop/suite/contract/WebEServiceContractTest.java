package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.capability.core.Readable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.EServiceTechnology;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.ApiInterface;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.page.EServiceEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceDetailPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ProducerEServiceListPage;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.utils.async.DelayUtils;
import it.pagopa.utils.RandomUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {
                TestBootApp.class,
                JunitContextConfig.class,
                WebJUnitSuitConfig.class
        }
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
public class WebEServiceContractTest {

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @TestFactory
    Stream<DynamicTest> shouldLoadProducerEServiceList() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;
        List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Erogazione", "I miei e-service");
        return Stream.of(UserRole.API, UserRole.ADMIN)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(tenant, role), tenant)
                        .on(ProducerEServiceListPage.class)
                        .tests(Stream.of(new WebScenario<>(
                                "e-service erogati accessibili all'utente " + role.name() + " del Comune di Milano",
                                page -> {

                                },
                                page -> {
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                            .as("E-service creation breadcrumb labels in order")
                                            .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);
                                    Assertions.assertThat(page.description().read())
                                            .as("Page description")
                                            .isEqualTo("Crea e gestisci i tuoi e-service.");
                                    //--End assertions for QA-18872 - QA-19844


                                }


                        ))));
    }

    @TestFactory
    Stream<DynamicTest> shouldLoadEServiceCatalog() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;

        return Stream.of(UserRole.API, UserRole.ADMIN)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(tenant, role), tenant)
                        .on(EServiceCatalogPage.class)
                        .tests(Stream.of(new WebScenario<>(
                                "catalogo e-service accessibile all'utente " + role.name() + " del Comune di Milano",
                                page -> DelayUtils.waitForSeconds(10),
                                EServiceCatalogPage::assertLoaded
                        ))));
    }

    @TestFactory
    Stream<DynamicTest> shouldShowEServiceDetailToProducer() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;
        List<String> EXPECTED_BREADCRUMB_LABELS = List.of("Erogazione", "I miei e-service", "Gestisci e-service");
        EService eService = interopJourney
                .withProducer(tenant, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .get(EService.class);

        return Stream.of(UserRole.ADMIN, UserRole.API)
                .flatMap(role -> webContractValidator
                        .as(User.getTenantUser(tenant, role), tenant)
                        .on(
                                ProducerEServiceDetailPage.class,
                                eService.getId().toString(),
                                eService.getActiveDescriptor().getId().toString()
                        )
                        .tests(Stream.of(new WebScenario<>(
                                "nome dell'e-service creato visibile all'utente " + role.name() + " del Comune di Milano",
                                page -> DelayUtils.waitForSeconds(10),
                                page -> {

                                    page.assertLoaded();
                                    page.pageTitle().readAndAssert(eService.getName());
                                    //--Start assertions for QA-18872 - QA-19844
                                    page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
                                    Assertions.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                                            .as("E-service creation breadcrumb labels in order")
                                            .containsExactlyElementsOf(EXPECTED_BREADCRUMB_LABELS);
                                    backButtonAbsenceCheck("Torna alle richieste");
                                    //--End assertions for QA-18872 - QA-19844
                                }
                        ))));
    }

    @TestFactory
    Stream<DynamicTest> shouldDisplayRestInterfaceAllowedFormatsHint() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;
        EService eService = interopJourney
                .withProducer(tenant, UserRole.ADMIN)
                .createEService(cmd -> cmd.technology(EServiceTechnology.REST))
                .get(EService.class);

        return webContractValidator
                .as(User.getTenantAdmin(tenant), tenant)
                .on(
                        EServiceEditPage.class,
                        eService.getId().toString(),
                        eService.getLastDraftDescriptor().getId().toString()
                )
                .tests(Stream.of(new WebScenario<>(
                        "formati consentiti per l'interfaccia di un e-service REST mostrati nello step specifiche tecniche",
                        page -> {

                            //--Start assertions for QA-18872 - QA-19844
                            backButtonAbsenceCheck("Torna agli e-service");
                            breadcrumbsAbsenceCheck();
                            Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
                            Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
                            Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo("/ui/it/erogazione/e-service");
                            //--End assertions for QA-18872 - QA-19844

                            page.generalDataForm().saveDraft();
                            page.thresholdAndAttributeForm().assertLoaded();
                            page.thresholdAndAttributeForm().saveDraftButton().click();
                            page.technicalSpecsForm().assertLoaded();
                        },
                        page -> page.technicalSpecsForm()
                                .formatsHint()
                                .readAndAssert("Puoi caricare solo file con estensione .yaml, .json")
                ), new WebScenario<>(
                        "modale di uscita nella pagina di modifica: 'Torna alla compilazione' mantiene la pagina, 'Esci' riporta alla lista",
                        page -> {},
                        //--Start assertions for QA-18872 - QA-19844
                        WebEServiceContractTest::assertExitDialog
                        //--End assertions for QA-18872 - QA-19844

                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldDisplaySoapInterfaceAllowedFormatsHint() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;
        EService eService = interopJourney
                .withProducer(tenant, UserRole.ADMIN)
                .createEService(cmd -> cmd.technology(EServiceTechnology.SOAP))
                .get(EService.class);

        return webContractValidator
                .as(User.getTenantAdmin(tenant), tenant)
                .on(
                        EServiceEditPage.class,
                        eService.getId().toString(),
                        eService.getLastDraftDescriptor().getId().toString()
                )
                .tests(Stream.of(new WebScenario<>(
                        "formati consentiti per l'interfaccia di un e-service SOAP mostrati nello step specifiche tecniche",
                        page -> {
                            page.generalDataForm().saveDraft();
                            page.thresholdAndAttributeForm().assertLoaded();
                            page.thresholdAndAttributeForm().saveDraftButton().click();
                            page.technicalSpecsForm().assertLoaded();
                        },
                        page -> page.technicalSpecsForm().formatsHint().readAndAssert("Puoi caricare solo file con estensione .wsdl, .xml")
                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldDisplayDocumentAllowedFormatsHint() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;
        EService eService = interopJourney
                .withProducer(tenant, UserRole.ADMIN)
                .createEService(cmd -> cmd.technology(EServiceTechnology.REST))
                .updateDescriptor(cmd -> cmd.apiInterface(ApiInterface.builder()
                                .name("interface").path("assets/origin-interface.yaml").build()),
                        EServiceDescriptorState.DRAFT)
                .get(EService.class);

        return webContractValidator
                .as(User.getTenantAdmin(tenant), tenant)
                .on(
                        EServiceEditPage.class,
                        eService.getId().toString(),
                        eService.getLastDraftDescriptor().getId().toString()
                )
                .tests(Stream.of(new WebScenario<>(
                        "formati consentiti per i documenti allegati di un e-service mostrati nello step informazioni aggiuntive",
                        page -> {
                            page.generalDataForm().saveDraft();
                            page.thresholdAndAttributeForm().assertLoaded();
                            page.thresholdAndAttributeForm().saveDraftButton().click();
                            page.technicalSpecsForm().assertLoaded();
                            page.technicalSpecsForm().saveDraftButton().click();
                            page.additionalInfoForm().assertLoaded();
                        },
                        page -> page.additionalInfoForm().documentFormatsHint().readAndAssert("Puoi caricare solo file con estensione .pdf, .json, .md, .yaml, .yml, .txt, .xsd, .wsdl, .xml")
                )));
    }

    @TestFactory
    Stream<DynamicTest> shouldDisplayImportAllowedFormatsHint() {
        Tenant tenant = Tenant.COMUNE_DI_MILANO;

        return webContractValidator
                .as(User.getTenantAdmin(tenant), tenant)
                .on(ProducerEServiceListPage.class)
                .tests(Stream.of(new WebScenario<>(
                        "formati consentiti per l'importazione di un e-service mostrati nel drawer importa",
                        page -> page.importButton().click(),
                        page -> page.importFormatsHint().readAndAssert("Puoi caricare solo file con estensione .zip")
                )));
    }

    private static String currentUrl() {
        return WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0).getLocation().getUrl();
    }

    /** Must be the last step of a scenario because "Esci" navigates away. */
    private static void assertExitDialog(EServiceEditPage page) {
        String newDescription = RandomUtils.randomAlphanumericName("descrizione-modificata", 12);
        page.generalDataForm().setEServiceDescription(newDescription);
        page.exitLink().click();

        var dialog = page.exitConfirmationDialog();
        dialog.awaitOpened();
        dialog.assertLoaded();
        Assertions.assertThat(dialog.backToEditingButton().isDisabled()).as("Back to editing must be enabled").isFalse();
        Assertions.assertThat(dialog.exitButton().isDisabled()).as("Exit must be enabled").isFalse();

        dialog.backToEditingButton().click();
        dialog.awaitClosed();

        Assertions.assertThat(currentUrl()).as("User must stay on the edit page").contains("/modifica");
        Assertions.assertThat(page.generalDataForm().getEServiceDescription())
                .as("Edited value must be preserved")
                .isEqualTo(newDescription);

        page.exitLink().click();
        dialog.awaitOpened();
        dialog.exitButton().click();
        PollingUtils.pollUntil(
                WebEServiceContractTest::currentUrl,
                url -> url.endsWith("/erogazione/e-service"),
                "User was not redirected to the producer e-service list"
        );
    }

    private static void backButtonAbsenceCheck(String text) {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='" + text + "']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to " + text + " link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }
}