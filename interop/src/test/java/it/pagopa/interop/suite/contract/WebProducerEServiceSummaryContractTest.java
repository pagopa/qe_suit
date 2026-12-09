package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.capability.core.Readable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.agreement.domain.AgreementApprovalPolicy;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice.domain.EServiceTechnology;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.ApiInterface;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.ProducerEServiceSummaryPage;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.EServiceSummaryCard.Field;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.GeneralInfoCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.TechnicalSpecsCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.AdditionalInfoCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.ThresholdsAttributesCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.provider_eservice_summary.ThresholdsAttributesCard.AttributeSection;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;
import java.util.List;

import static it.pagopa.interop.web.eservice.infrastructure.suit.page.ProducerEServiceSummaryPage.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.TestConstructor.AutowireMode.ALL;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class}
)
@TestConstructor(autowireMode = ALL)
@RequiredArgsConstructor
@DisplayName("Web E-Service Summary Contract Test")
public class WebProducerEServiceSummaryContractTest {

    private static final List<String> EXPECTED_BREADCRUMB_LABELS = List.of(
            "Erogazione", "I miei e-service", "Modifica e-service", "Riepilogo"
    );
    private static final String EXPECTED_EROGAZIONE_BREADCRUMB_HREF = "/ui/it/erogazione";
    private static final String EXPECTED_MY_ESERVICES_BREADCRUMB_HREF = "/ui/it/erogazione/e-service";
    private static final String ESERVICE_DESCRIPTION = "Descrizione e-service per il riepilogo";
    private static final String VERSION_DESCRIPTION = "Versione per il test contrattuale del riepilogo";
    private static final EServiceTechnology ESERVICE_TECHNOLOGY = EServiceTechnology.REST;
    private static final boolean ASYNC_EXCHANGE = false;
    private static final boolean PERSONAL_DATA = false;
    private static final boolean CONSUMER_DELEGABLE = true;
    private static final boolean CLIENT_ACCESS_DELEGABLE = true;
    private static final boolean SIGNAL_HUB_ENABLED = false;
    private static final int DAILY_CALLS_PER_CONSUMER = 1;
    private static final int DAILY_CALLS_TOTAL = 2;
    private static final String AUDIENCE = "QA";
    private static final AgreementApprovalPolicy APPROVAL_POLICY = AgreementApprovalPolicy.AUTOMATIC;
    private static final String INTERFACE_NAME = "Specifica API_" + ESERVICE_DESCRIPTION + "_Comune di Milano_v" + 1;

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;

    @TestFactory
    Stream<DynamicTest> summaryPageContractTests() {
        EService eService = prepareDraft();
        String[] pathParams = {eService.getId().toString(), eService.getLastDraftDescriptor().getId().toString()};
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(ProducerEServiceSummaryPage.class, pathParams)
                .tests(Stream.of(
                        new WebScenario<>("Verifica riepilogo e dettagli delle quattro card",
                                page -> {
                                },
                                page -> {
                                    assertHeaderAndBreadcrumbs(page, eService);
                                    assertSummaryCards(page);
                                    assertFooterActions(page);
                                    assertGeneralInfoCard(page);
                                    assertThresholdsAttributesCard(page);
                                    assertTechnicalSpecsCard(page);
                                    assertAdditionalInfoCard(page);
                                })
                ));
    }

    private EService prepareDraft() {
        return interopJourney
                .switchChannel(Channel.BFF)
                .withProducer(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .createEService(
                        config -> config
                                .description(ESERVICE_DESCRIPTION)
                                .technology(ESERVICE_TECHNOLOGY)
                                .handlePersonalData(PERSONAL_DATA)
                                .isConsumerDelegable(CONSUMER_DELEGABLE)
                                .isClientAccessDelegable(CLIENT_ACCESS_DELEGABLE)
                                .isSignalHubEnabled(SIGNAL_HUB_ENABLED),
                        EServiceDescriptorState.DRAFT
                )
                .updateDescriptor(config -> config
                                .description(VERSION_DESCRIPTION)
                                .audience(List.of(AUDIENCE))
                                .voucherLifespan(60)
                                .agreementApprovalPolicy(APPROVAL_POLICY)
                                .dailyCallsPerConsumer(DAILY_CALLS_PER_CONSUMER)
                                .dailyCallsTotal(DAILY_CALLS_TOTAL)
                                .apiInterface(ApiInterface.builder()
                                        .name(INTERFACE_NAME).path("assets/origin-interface.yaml").build()),
                        EServiceDescriptorState.DRAFT
                )
                .get(EService.class);
    }


    private void assertHeaderAndBreadcrumbs(ProducerEServiceSummaryPage page, EService eService) {
        //--Start assertions for QA-18872 - QA-19844
        backButtonAbsenceCheck();
        breadcrumbsAbsenceCheck();
        Assertions.assertThat(page.exitLink().exists(Gettable.FindPolicy.CLICKABLE)).as("The exit link must be clickable").isTrue();
        Assertions.assertThat(page.exitLink().read()).as("The exit link text must be correct").contains("Esci");
        Assertions.assertThat(page.exitLink().getHref()).as("The exit link must be correct").isEqualTo("/ui/it/erogazione/e-service");
        //--End assertions for QA-18872 - QA-19844


        // ES-SUMM-06 - Verify that the page title is present and populated
        assertThat(page.pageTitle().get().isPresent()).as("Titolo e-service presente").isTrue();
        assertThat(page.pageTitle().read()).as("Titolo e-service valorizzato").isNotBlank();

        // ES-SUMM-07 - Verify that the draft status is present and populated
        assertThat(page.statusChip().get().isPresent()).as("Stato bozza presente").isTrue();
        page.statusChip().readAndAssert(STATUS_DRAFT);
    }

    private static void backButtonAbsenceCheck (){
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//a[normalize-space()='Torna agli e-service']"),
                        Gettable.FindPolicy.PRESENT))
                .as("Back to purposes link should not be present").isFalse();
    }

    private static void breadcrumbsAbsenceCheck() {
        IWebPresentationApiAdapter adapter = WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        Assertions.assertThat(adapter.exists(XPathSelector.of("//nav[contains(@class, 'MuiBreadcrumbs-root')]"),
                        Gettable.FindPolicy.PRESENT))
                .as("Breadcrumbs should not be present").isFalse();
    }

    private void assertSummaryCards(ProducerEServiceSummaryPage page) {
        // ES-SUMM-08...ES-SUMM-11 - Verify that the cards are present, in the correct order and have the correct title and subtitle
        assertThat(page.summaryCards())
                .extracting(card -> card.header().title().read())
                .containsExactly(
                        CARD_GENERAL_INFO,
                        CARD_THRESHOLDS_ATTRIBUTES,
                        CARD_TECH_SPECS,
                        CARD_ADDITIONAL_INFO
                );
        assertThat(page.summaryCards())
                .extracting(card -> card.header().subtitle().read())
                .containsExactly(
                        "1", "2", "3", "4"
                );
        //Verify that only the first card is initially expanded and the others are closed
        assertThat(page.summaryCards())
                .as("Stato iniziale delle card: solo Informazioni generali espansa")
                .extracting(card -> card.header().get()
                        .orElseThrow(() -> new AssertionError("Intestazione della card non presente"))
                        .getAttributes().get("aria-expanded"))
                .containsExactly("true", "false", "false", "false");
    }

    private void assertGeneralInfoCard(ProducerEServiceSummaryPage page) {
        //Verify that the General Info card has the correct content and values
        GeneralInfoCard card = page.generalInfoCard();
        var content = card.content();
        assertField(content.description(), GeneralInfoCard.DESCRIPTION, ESERVICE_DESCRIPTION);
        assertField(content.dataExchange(), GeneralInfoCard.DATA_EXCHANGE, ASYNC_EXCHANGE ? "Asincrono" : "Sincrono");
        assertField(content.apiTechnology(), GeneralInfoCard.API_TECHNOLOGY, ESERVICE_TECHNOLOGY.getValue());
        assertField(content.personalData(), GeneralInfoCard.PERSONAL_DATA, yesNo(PERSONAL_DATA));
        assertField(content.consumerDelegable(), GeneralInfoCard.CONSUMER_DELEGABLE, yesNo(CONSUMER_DELEGABLE));
        assertField(content.clientAccessDelegable(), GeneralInfoCard.CLIENT_ACCESS_DELEGABLE, yesNo(CLIENT_ACCESS_DELEGABLE));
        assertField(content.signalHub(), GeneralInfoCard.SIGNAL_HUB, "No, non è attivo");
    }

    private void assertThresholdsAttributesCard(ProducerEServiceSummaryPage page) {
        //Verify that the Thresholds and Attributes card has the correct content and values
        ThresholdsAttributesCard card = page.thresholdsAttributesCard();
        card.expand();
        assertThat(card.header().get()
                .orElseThrow(() -> new AssertionError("Intestazione Soglie e attributi non presente"))
                .getAttributes())
                .as("Card Soglie e attributi espansa dopo l'apertura")
                .containsEntry("aria-expanded", "true");

        var content = card.content();
        content.apiCallThresholdsTitle().readAndAssert(ThresholdsAttributesCard.API_CALL_THRESHOLDS);
        assertField(content.dailyCallsPerConsumer(), ThresholdsAttributesCard.PER_CONSUMER,
                DAILY_CALLS_PER_CONSUMER + " chiamate API/giorno");
        assertField(content.dailyCallsTotal(), ThresholdsAttributesCard.TOTAL,
                DAILY_CALLS_TOTAL + " chiamate API/giorno");
        assertAttributeSection(content.certifiedAttributes(), ThresholdsAttributesCard.CERTIFIED_ATTRIBUTES,
                "Sono attributi certificati da una fonte autoritativa riconosciuta.",
                "Questo e-service non richiede attributi certificati");
        assertAttributeSection(content.verifiedAttributes(), ThresholdsAttributesCard.VERIFIED_ATTRIBUTES,
                "Sono attributi verificati da altre organizzazioni, con la possibilità di richiedere una verifica dall’erogatore.",
                "Questo e-service non richiede attributi verificati");
        assertAttributeSection(content.declaredAttributes(), ThresholdsAttributesCard.DECLARED_ATTRIBUTES,
                "Sono attributi dichiarati dal fruitore stesso durante la richiesta di fruizione. Non è necessaria una verifica dell’erogatore.",
                "Questo e-service non richiede attributi dichiarati");
    }

    private void assertAttributeSection(AttributeSection section, String title, String description, String emptyMessage) {
        section.title().readAndAssert(title);
        section.description().readAndAssert(description);
        section.emptyStateMessage().readAndAssert(emptyMessage);
    }

    private void assertTechnicalSpecsCard(ProducerEServiceSummaryPage page) {
        //Verify that the Technical Specs card has the correct content and values
        TechnicalSpecsCard card = page.technicalSpecsCard();
        card.expand();
        assertThat(card.header().get()
                .orElseThrow(() -> new AssertionError("Intestazione Specifiche tecniche non presente"))
                .getAttributes())
                .as("Card Specifiche tecniche espansa dopo l'apertura")
                .containsEntry("aria-expanded", "true");

        var content = card.content();
        content.apiInterface().label().readAndAssert(TechnicalSpecsCard.INTERFACE);
        content.apiInterface().attachmentButton().readAndAssert(INTERFACE_NAME);
        assertThat(content.apiInterface().attachmentButton().isDisabled())
                .as("Pulsante interfaccia abilitato").isFalse();
        assertField(content.audience(), TechnicalSpecsCard.AUDIENCE, AUDIENCE);
        assertField(content.voucherLifespan(), TechnicalSpecsCard.VOUCHER_LIFESPAN, "1 minuto");
    }

    private void assertAdditionalInfoCard(ProducerEServiceSummaryPage page) {
        //Verify that the Additional Info card has the correct content and values
        AdditionalInfoCard card = page.additionalInfoCard();
        card.expand();
        assertThat(card.header().get()
                .orElseThrow(() -> new AssertionError("Intestazione Informazioni aggiuntive non presente"))
                .getAttributes())
                .as("Card Informazioni aggiuntive espansa dopo l'apertura")
                .containsEntry("aria-expanded", "true");

        var content = card.content();
        assertField(content.versionDescription(), AdditionalInfoCard.VERSION_DESCRIPTION, VERSION_DESCRIPTION);
        assertField(content.manualApproval(), AdditionalInfoCard.MANUAL_APPROVAL,
                yesNo(APPROVAL_POLICY == AgreementApprovalPolicy.MANUAL));
    }

    private void assertFooterActions(ProducerEServiceSummaryPage page) {
        // ES-SUMM-12...ES-SUMM-14 - Verify that the action buttons are present and enabled
        assertThat(page.deleteDraftButton().isDisabled()).as("Elimina bozza abilitato").isFalse();
        page.deleteDraftButton().readAndAssert(BTN_DELETE_DRAFT);

        assertThat(page.editDraftButton().isDisabled()).as("Modifica bozza abilitato").isFalse();
        page.editDraftButton().readAndAssert(BTN_EDIT_DRAFT);

        assertThat(page.publishButton().isDisabled()).as("Pubblica abilitato").isFalse();
        page.publishButton().readAndAssert(BTN_PUBLISH);
    }


    private static String yesNo(boolean value) {
        return value ? "Sì" : "No";
    }

    private void assertField(Field field, String expectedLabel, String expectedValue) {
        field.label().readAndAssert(expectedLabel);
        field.value().readAndAssert(expectedValue);
    }
}
