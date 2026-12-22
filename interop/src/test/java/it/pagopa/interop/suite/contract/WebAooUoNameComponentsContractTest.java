package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.application.context.EntityStore;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.eservice_template.infrastructure.BffEServiceTemplateRequestFactory;
import it.pagopa.interop.common.agreement.domain.Agreement;
import it.pagopa.interop.common.agreement.domain.AgreementState;
import it.pagopa.interop.common.delegation.application.command.ProducerDelegationCreationCommand;
import it.pagopa.interop.common.delegation.domain.DelegationState;
import it.pagopa.interop.common.eservice.application.EServiceDescriptorUseCase;
import it.pagopa.interop.common.eservice.application.command.EServiceCreationCommand;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplate;
import it.pagopa.interop.common.eservice_template.domain.EServiceTemplateVersionState;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantRef;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TableRow;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose.application.PurposeCommandFactory;
import it.pagopa.interop.common.purpose.application.PurposeCreateCommand;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplate;
import it.pagopa.interop.common.purpose_template.domain.PurposeTemplateState;
import it.pagopa.interop.web.agreement.infrastructure.page.ProducerAgreementListPage;
import it.pagopa.interop.web.attribute.infrastructure.page.CertifyingTenantPage;
import it.pagopa.interop.web.attribute.infrastructure.page.TenantDataAndAttributesPage;
import it.pagopa.interop.web.eservice.infrastructure.page.*;
import it.pagopa.interop.web.eservice.infrastructure.page.component.EServiceTemplateCatalogCard;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.EServiceCatalogPage;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationDelegationsPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposesListPage;
import it.pagopa.interop.web.purpose_template.infrastructure.page.ConsumerPurposeTemplateDetailsPage;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.page.ConsumerPurposeTemplateCatalogPage;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {
        TestBootApp.class, JunitContextConfig.class, WebJUnitSuitConfig.class })
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
@Tag("aoo-uo-attributes")
@DisplayName("Web Contract Test - AOO and UO names on web components for all kind of API calls")
public class WebAooUoNameComponentsContractTest {

    private static final String PRODUCER_DELEGATION_LOCK =
            "producer-delegation-availability:COMUNE_DI_MILANO";

    private final WebBrowserContractValidator webContractValidator;
    private final InteropJourney interopJourney;
    private final EServiceDescriptorUseCase eServiceDescriptorUseCase;
    private final PurposeCommandFactory purposeCommandFactory;
    private final EntityStore entityStore;

    @TestFactory
    @DisplayName("Verifica nomi AOO-UO in pagina catalogo e-service")
    Stream<DynamicTest> aooUoNamesInEServiceCatalogContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant consumer = Tenant.COMUNE_DI_MILANO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        EServiceCreationCommand eServiceCommand =
                eServiceDescriptorUseCase.getDefaultEServiceCreationCommand(false);
        eServiceCommand.name("nomi-aoo-uo-1a-" + System.currentTimeMillis());
        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.PUBLISHED);

        eServiceCommand.name("nomi-aoo-uo-1b-" + System.currentTimeMillis());
        interopJourney
                .withProducer(uoProducer1, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.PUBLISHED);

        eServiceCommand.name("nomi-aoo-uo-1c-" + System.currentTimeMillis());
        interopJourney
                .withProducer(uoProducer2, UserRole.ADMIN)
                .createEService(eServiceCommand, EServiceDescriptorState.PUBLISHED);

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(EServiceCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica componenti dropdown e titolo card con nomi AOO e UO",
                                page -> {
                                    page.eServiceTabs().tabs().get(1).click();
                                    page.searchByName().fill("nomi-aoo-uo-1");
                                    page.searchButton().click();
                                    page.searchByProvider().openButton().click();
                                },
                                page -> {
                                    // Nomi degli erogatori su dropdown presenti su 2 righe
                                    page.searchByProvider().assertItemExists(
                                            aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.searchByProvider().assertItemExists(
                                            uoProducer1.getName() + " - " + aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.searchByProvider().assertItemExists(
                                            uoProducer2.getName(),
                                            mainTenant.getName()
                                    );

                                    // Nomi degli erogatori su card e-service su 2 righe
                                    page.assertCardWithHeadingExists(
                                            aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.assertCardWithHeadingExists(
                                            uoProducer1.getName() + " - " + aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.assertCardWithHeadingExists(
                                            uoProducer2.getName(),
                                            mainTenant.getName()
                                    );
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO-UO in pagina richieste fruizione inviate")
    Stream<DynamicTest> aooUoNamesInConsumerAgreementListContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant consumer = Tenant.COMUNE_DI_MILANO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);

        EService aooEService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(aooEService, AgreementState.ACTIVE);

        interopJourney
                .withProducer(uoProducer1, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);

        EService uo1EService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(uo1EService, AgreementState.ACTIVE);

        interopJourney
                .withProducer(uoProducer2, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);

        EService uo2EService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(uo2EService, AgreementState.ACTIVE);

        record EServiceData(EService eService, String expectedProducerName, String subunitNameFormat) {}

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(ConsumerAgreementsListPage.class, "")
                .tests(Stream.of(
                        new EServiceData(aooEService, aooProducer.getName(), "AOO"),
                        new EServiceData(uo1EService, uoProducer1.getName() + " - " + aooProducer.getName(), "UO - AOO"),
                        new EServiceData(uo2EService, uoProducer2.getName(), "UO - Ente")
                )
                        .map(eServiceData -> new WebScenario<>(
                                "Verifica colonna tabella con nome Erogatore " + eServiceData.subunitNameFormat(),
                                page -> {
                                    page.eServiceFilterInput().selectOption(eServiceData.eService().getName());
                                    page.searchButton().click();
                                },
                                page -> {
                                    // Verifica colonna Erogatore con nomi AOO e UO su 2 righe
                                    Assertions.assertThat(page.agreementsTable().readCurrentRows().get(0).get(1))
                                            .as("Erogatore colonna tabella")
                                            .isEqualToIgnoringCase(eServiceData.expectedProducerName() + "\n" + mainTenant.getName());
                                }
                        )));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO sotto ente in pagina dettagli accordo fruizione")
    Stream<DynamicTest> aooUoUnderTenantNamesInConsumerAgreementDetailsContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(uoConsumer, UserRole.ADMIN)
                .linkAgreement(
                        entityStore.getLastOrThrow(EService.class),
                        AgreementState.ACTIVE
                );
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);

        return webContractValidator
                .as(User.getTenantAdmin(uoConsumer), uoConsumer)
                .on(ConsumerAgreementDetailsPage.class, agreement.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>("Verifica campo con nome AOO e UO sotto ente",
                                page -> {
                                },
                                page -> {
                                    Assertions.assertThat(page.producerNameLabel().read())
                                            .as("Campo Erogatore")
                                            .isEqualToIgnoringCase(aooProducer.getName() + " - " + mainTenant.getName());
                                    Assertions.assertThat(page.consumerNameLabel().read())
                                            .as("Campo Fruitore")
                                            .isEqualToIgnoringCase(uoConsumer.getName() + " - " + mainTenant.getName());
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO sotto AOO in pagina dettagli accordo fruizione")
    Stream<DynamicTest> aooUoUnderAooNamesInConsumerAgreementDetailsContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;

        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(uoConsumer, UserRole.ADMIN)
                .linkAgreement(
                        entityStore.getLastOrThrow(EService.class),
                        AgreementState.ACTIVE
                );
        Agreement agreement = entityStore.getLastOrThrow(Agreement.class);

        return webContractValidator
                .as(User.getTenantAdmin(uoConsumer), uoConsumer)
                .on(ConsumerAgreementDetailsPage.class, agreement.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>("Verifica campo con nome AOO e UO sotto AOO",
                                page -> {
                                },
                                page -> {
                                    Assertions.assertThat(page.producerNameLabel().read())
                                            .as("Campo Erogatore")
                                            .isEqualToIgnoringCase(aooProducer.getName() + " - " + mainTenant.getName());
                                    Assertions.assertThat(page.consumerNameLabel().read())
                                            .as("Campo Fruitore")
                                            .isEqualToIgnoringCase(uoConsumer.getName() + " - " + aooProducer.getName() + " - " + mainTenant.getName());
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina fruizione template finalità")
    Stream<DynamicTest> aooUoNamesOnConsumerPurposeTemplateCatalogContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant aooConsumer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoConsumer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withConsumer(aooConsumer, UserRole.ADMIN)
                .createPurposeTemplate(aooConsumer, PurposeTemplateState.PUBLISHED);
        PurposeTemplate aooPurposeTemplate = entityStore.getLastOrThrow(PurposeTemplate.class);

        interopJourney
                .withConsumer(uoConsumer1, UserRole.ADMIN)
                .createPurposeTemplate(uoConsumer1, PurposeTemplateState.PUBLISHED);
        PurposeTemplate uoPurposeTemplate1 = entityStore.getLastOrThrow(PurposeTemplate.class);

        interopJourney
                .withConsumer(uoConsumer2, UserRole.ADMIN)
                .createPurposeTemplate(uoConsumer2, PurposeTemplateState.PUBLISHED);
        PurposeTemplate uoPurposeTemplate2 = entityStore.getLastOrThrow(PurposeTemplate.class);

        return webContractValidator
                .as(User.getTenantAdmin(aooConsumer), aooConsumer)
                .on(ConsumerPurposeTemplateCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica footer card con nome AOO",
                                page -> {
                                    page.setNameFilter(aooPurposeTemplate.getTitle());
                                    page.searchButton().click();
                                },
                                page -> {
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameFirstRow().read())
                                            .as("Prima riga su card footer")
                                            .isEqualToIgnoringCase(aooConsumer.getName());
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameSecondRow().read())
                                            .as("Seconda riga su card footer")
                                            .isEqualToIgnoringCase(mainTenant.getName());
                                }
                        ),
                        new WebScenario<>("Verifica footer card con nome UO sotto AOO",
                                page -> {
                                    page.setNameFilter(uoPurposeTemplate1.getTitle());
                                    page.searchButton().click();
                                },
                                page -> {
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameFirstRow().read())
                                            .as("Prima riga su card footer")
                                            .isEqualToIgnoringCase(uoConsumer1.getName() + " - " + aooConsumer.getName());
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameSecondRow().read())
                                            .as("Seconda riga su card footer")
                                            .isEqualToIgnoringCase(mainTenant.getName());
                                }
                        ),
                        new WebScenario<>("Verifica footer card con nome UO sotto ente",
                                page -> {
                                    page.setNameFilter(uoPurposeTemplate2.getTitle());
                                    page.searchButton().click();
                                },
                                page -> {
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameFirstRow().read())
                                            .as("Prima riga su card footer")
                                            .isEqualToIgnoringCase(uoConsumer2.getName());
                                    Assertions.assertThat(page.purposeTemplateCard().footer().nameSecondRow().read())
                                            .as("Seconda riga su card footer")
                                            .isEqualToIgnoringCase(mainTenant.getName());
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina richieste fruizione ricevute")
    Stream<DynamicTest> aooUoNamesInProducerAgreementListContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant aooConsumer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoConsumer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .withConsumer(aooConsumer, UserRole.ADMIN)
                .linkAgreement(
                        entityStore.getLastOrThrow(EService.class),
                        AgreementState.ACTIVE
                )
                .withConsumer(uoConsumer1, UserRole.ADMIN)
                .linkAgreement(
                        entityStore.getLastOrThrow(EService.class),
                        AgreementState.ACTIVE
                )
                .withConsumer(uoConsumer2, UserRole.ADMIN)
                .linkAgreement(
                        entityStore.getLastOrThrow(EService.class),
                        AgreementState.ACTIVE
                );

        EService eService = entityStore.getLastOrThrow(EService.class);

        return webContractValidator
                .as(User.getTenantAdmin(producer), producer)
                .on(ProducerAgreementListPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica nome fruitore AOO-UO su dropdown e colonna tabella",
                                page -> {
                                    page.eServiceFilterInput().selectOption(eService.getName());
                                    page.searchButton().click();
                                    page.consumerFilterInput().openButton().click();
                                },
                                page -> {
                                    // Nomi fruitori su dropdown presenti su 2 righe
                                    page.consumerFilterInput().assertItemExists(2,
                                            aooConsumer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.consumerFilterInput().assertItemExists(2,
                                            uoConsumer1.getName() + " - " + aooConsumer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.consumerFilterInput().assertItemExists(2,
                                            uoConsumer2.getName(),
                                            mainTenant.getName()
                                    );
                                    // Nomi fruitori su colonna tabella presenti su 2 righe
                                    Assertions.assertThat(page.resultList().readCurrentRows().stream()
                                                    .map(row -> row.get(1))
                                                    .toList())
                                            .as("Colonna Fruitore su tabella")
                                            .usingElementComparator(String.CASE_INSENSITIVE_ORDER)
                                            .containsExactlyInAnyOrder(
                                                    aooConsumer.getName() + "\n" + mainTenant.getName(),
                                                    uoConsumer1.getName() + " - " + aooConsumer.getName() + "\n" + mainTenant.getName(),
                                                    uoConsumer2.getName() + "\n" + mainTenant.getName()
                                            );
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina finalità ricevute")
    Stream<DynamicTest> aooUoNamesInProducerPurposeListContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant aooConsumer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoConsumer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);

        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(aooConsumer, UserRole.ADMIN)
                .linkAgreement(eService, AgreementState.ACTIVE)
                .createPurpose(PurposeVersionState.ACTIVE)
                .withConsumer(uoConsumer1, UserRole.ADMIN)
                .linkAgreement(eService, AgreementState.ACTIVE)
                .createPurpose(PurposeVersionState.ACTIVE)
                .withConsumer(uoConsumer2, UserRole.ADMIN)
                .linkAgreement(eService, AgreementState.ACTIVE)
                .createPurpose(PurposeVersionState.ACTIVE);

        return webContractValidator
                .as(User.getTenantAdmin(producer), producer)
                .on(ProducerPurposesListPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica nome fruitore AOO-UO su dropdown e colonna tabella",
                                page -> {
                                    page.eServiceFilterInput().selectOption(eService.getName());
                                    page.searchButton().click();
                                },
                                page -> {
                                    Assertions.assertThat(page.purposesTable().readCurrentRows().stream()
                                                    .map(row -> row.get(1))
                                                    .toList())
                                            .as("Colonna Fruitore su tabella")
                                            .usingElementComparator(String.CASE_INSENSITIVE_ORDER)
                                            .containsExactlyInAnyOrder(
                                                    aooConsumer.getName() + "\n" + mainTenant.getName(),
                                                    uoConsumer1.getName() + " - " + aooConsumer.getName() + "\n" + mainTenant.getName(),
                                                    uoConsumer2.getName() + "\n" + mainTenant.getName()
                                            );
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina catalogo template e-service")
    Stream<DynamicTest> aooUoNamesInProducerEServiceTemplatesCatalogContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(aooProducer)
                .createEServiceTemplate(EServiceTemplateVersionState.PUBLISHED)
                .withProducer(uoProducer1)
                .createEServiceTemplate(EServiceTemplateVersionState.PUBLISHED)
                .withProducer(uoProducer2)
                .createEServiceTemplate(EServiceTemplateVersionState.PUBLISHED);

        return webContractValidator
                .as(User.getTenantAdmin(aooProducer), aooProducer)
                .on(ProducerEServiceTemplatesCatalogPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica nome fruitore AOO-UO su dropdown e intestazione card",
                                page -> {
                                    page.creatorFilterInput().openButton().click();
                                    page.creatorFilterInput().menu().checkItem(aooProducer.getName());
                                    page.creatorFilterInput().menu().checkItem(uoProducer1.getName() + " - " + aooProducer.getName());
                                    page.creatorFilterInput().menu().checkItem(uoProducer2.getName());
                                    page.searchButton().click();
                                },
                                page -> {
                                    List<EServiceTemplateCatalogCard> cards = page.templateCards();
                                    for (String expectedProducerName : List.of(
                                            aooProducer.getName(),
                                            uoProducer1.getName() + " - " + aooProducer.getName(),
                                            uoProducer2.getName()
                                    )) {
                                        Assertions.assertThat(cards)
                                                .as("Card template e-service con intestazione erogatore: '%s' e '%s'",
                                                        expectedProducerName, mainTenant.getName())
                                                .anySatisfy(card -> {
                                                    Assertions.assertThat(card.producerName().size())
                                                            .isEqualTo(2);
                                                    Assertions.assertThat(card.producerName().get(0).read())
                                                            .isEqualToIgnoringCase(expectedProducerName);
                                                    Assertions.assertThat(card.producerName().get(1).read())
                                                            .isEqualToIgnoringCase(mainTenant.getName());
                                                });
                                    }
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina dettagli dai miei template e-service")
    Stream<DynamicTest> aooUoNamesInProducerEServiceTemplateDetailsContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        final BffEServiceTemplateRequestFactory factory = new BffEServiceTemplateRequestFactory();
        interopJourney
                .withProducer(aooProducer)
                .createEServiceTemplate(EServiceTemplateVersionState.PUBLISHED)
                .createPublishedEServiceTemplateInstance(
                        entityStore.getLastOrThrow(EServiceTemplate.class),
                        factory.defaultCreationEServiceTemplateInstanceCommand().instanceLabel("published"),
                        "ES-1"
                ).withProducer(uoProducer1)
                .createPublishedEServiceTemplateInstance(
                        entityStore.getLastOrThrow(EServiceTemplate.class),
                        factory.defaultCreationEServiceTemplateInstanceCommand().instanceLabel("published"),
                        "ES-2"
                )
                .withProducer(uoProducer2)
                .createPublishedEServiceTemplateInstance(
                        entityStore.getLastOrThrow(EServiceTemplate.class),
                        factory.defaultCreationEServiceTemplateInstanceCommand().instanceLabel("published"),
                        "ES-3"
                );

        EServiceTemplate template = entityStore.getLastOrThrow(EServiceTemplate.class);

        return webContractValidator
                .as(User.getTenantAdmin(aooProducer), aooProducer)
                .on(ProducerEServiceTemplateDetailsPage.class,
                        template.getId().toString(), template.getLatestVersion().getId().toString()
                )
                .tests(Stream.of(
                        new WebScenario<>("Verifica nome fruitore AOO-UO su dropdown e intestazione card",
                                page -> {
                                    page.tenantsTabButton().click();
                                },
                                page -> {
                                    Assertions.assertThat(page.tenantsTabPanel().instancesTable().readCurrentRows().stream()
                                                    .map(row -> row.get(0))
                                                    .toList())
                                            .as("Colonna Ente (erogatore) su tabella")
                                            .usingElementComparator(String.CASE_INSENSITIVE_ORDER)
                                            .containsExactlyInAnyOrder(
                                                    aooProducer.getName() + "\n" + mainTenant.getName(),
                                                    uoProducer1.getName() + " - " + aooProducer.getName() + "\n" + mainTenant.getName(),
                                                    uoProducer2.getName() + "\n" + mainTenant.getName()
                                            );
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO-UO in pagina ente certificatore")
    Stream<DynamicTest> aooUoNamesInCertifyingTenantContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant aooConsumer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoConsumer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoConsumer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createCertifiedAttribute()
                .assignCertifiedAttribute(TenantRef.of(aooConsumer.getOrganizationId()))
                .assignCertifiedAttribute(TenantRef.of(uoConsumer1.getOrganizationId()))
                .assignCertifiedAttribute(TenantRef.of(uoConsumer2.getOrganizationId()));

        return webContractValidator
                .as(User.getTenantAdmin(producer), producer)
                .on(CertifyingTenantPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica colonna tabella con nome AOO e UO",
                                page -> {
                                    page.attributeTabs().tabs().get(1).click();
                                    page.resultsPerPageSelector().selectOption("36");
                                },
                                page -> assertAooUoNamesInColumnBrowsingResultsTable(
                                        page.assignedAttributesTable(), page.pagination(), 0, "Ente assegnatario",
                                        mainTenant, aooConsumer, uoConsumer1, uoConsumer2)
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO-UO in pagina deleghe conferite")
    @ResourceLock(PRODUCER_DELEGATION_LOCK)
    Stream<DynamicTest> aooUoNamesInGrantedDelegationsContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        // Conferire deleghe di e-service a vari producer AOO/UO
        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(producer)
                        .delegate(aooProducer)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build())
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(producer)
                        .delegate(uoProducer1)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build())
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(producer)
                        .delegate(uoProducer2)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build());

        return webContractValidator
                .as(User.getTenantAdmin(producer), producer)
                .on(OrganizationDelegationsPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica colonna tabella con nome AOO e UO",
                                page -> {
                                    page.delegationTabs().tabs().get(0).click();
                                    page.resultsPerPageSelector().selectOption("36");
                                },
                                page -> assertAooUoNamesInColumnBrowsingResultsTable(
                                        page.grantedDelegationsTable(), page.pagination(),
                                        2, "Delega conferita a",
                                        mainTenant, aooProducer, uoProducer1, uoProducer2
                                )
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO-UO in pagina deleghe ricevute")
    @ResourceLock(PRODUCER_DELEGATION_LOCK)
    Stream<DynamicTest> aooUoNamesInReceivedDelegationsContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant producer = Tenant.COMUNE_DI_MILANO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        // Vari producer AOO/UO conferiscono deleghe a un tenant
        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(aooProducer)
                        .delegate(producer)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build())
                .withProducer(uoProducer1, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(uoProducer1)
                        .delegate(producer)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build())
                .withProducer(uoProducer2, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED)
                .createProducerDelegation(ProducerDelegationCreationCommand.builder()
                        .delegator(uoProducer2)
                        .delegate(producer)
                        .eServiceRef(entityStore.getLastOrThrow(EService.class).getRef())
                        .targetState(DelegationState.ACTIVE)
                        .build());

        return webContractValidator
                .as(User.getTenantAdmin(producer), producer)
                .on(OrganizationDelegationsPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica colonna tabella con nome AOO e UO",
                                page -> {
                                    page.delegationTabs().tabs().get(1).click();
                                    page.resultsPerPageSelector().selectOption("36");
                                },
                                page -> assertAooUoNamesInColumnBrowsingResultsTable(
                                        page.receivedDelegationsTable(), page.pagination(),
                                        2, "Delega richiesta da",
                                        mainTenant, aooProducer, uoProducer1, uoProducer2
                                )
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica nomi AOO e UO in pagina finalità inviate")
    Stream<DynamicTest> aooUoNamesInConsumerPurposeListContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        Tenant consumer = Tenant.COMUNE_DI_MILANO;
        Tenant aooProducer = Tenant.COMANDO_VVF_DI_RIETI;
        Tenant uoProducer1 = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        Tenant uoProducer2 = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;

        interopJourney
                .withProducer(aooProducer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService aooEService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(aooEService, AgreementState.ACTIVE);
        PurposeCreateCommand purposeCommand = purposeCommandFactory.defaultCreateCommand()
                .title("aoo-uo-purpose-" + System.currentTimeMillis());
        interopJourney.createPurpose(purposeCommand, PurposeVersionState.ACTIVE);

        interopJourney
                .withProducer(uoProducer1, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService uo1EService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(uo1EService, AgreementState.ACTIVE);
        purposeCommand = purposeCommandFactory.defaultCreateCommand()
                .title("aoo-uo-purpose-" + System.currentTimeMillis());
        interopJourney.createPurpose(purposeCommand, PurposeVersionState.ACTIVE);

        interopJourney
                .withProducer(uoProducer2, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService uo2EService = entityStore.getLastOrThrow(EService.class);
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .linkAgreement(uo2EService, AgreementState.ACTIVE);
        purposeCommand = purposeCommandFactory.defaultCreateCommand()
                .title("aoo-uo-purpose-" + System.currentTimeMillis());
        interopJourney.createPurpose(purposeCommand, PurposeVersionState.ACTIVE);

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(ConsumerPurposesListPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica colonna tabella Erogatore con nome AOO e UO",
                                page -> {
                                    page.purposeNameFilterInput().fill("aoo-uo-purpose");
                                    page.searchButton().click();
                                    page.providerFilterInput().openButton().click();
                                },
                                page -> {
                                    // Nomi erogatori su dropdown presenti su 2 righe
                                    page.providerFilterInput().assertItemExists(2,
                                            aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.providerFilterInput().assertItemExists(2,
                                            uoProducer1.getName() + " - " + aooProducer.getName(),
                                            mainTenant.getName()
                                    );
                                    page.providerFilterInput().assertItemExists(2,
                                            uoProducer2.getName(),
                                            mainTenant.getName()
                                    );
                                    // Nomi erogatori su colonna tabella presenti su 2 righe
                                    Assertions.assertThat(page.purposesTable().readCurrentRows().stream()
                                                    .map(row -> row.get(2))
                                                    .distinct()
                                                    .toList())
                                            .as("Colonna Erogatore su tabella")
                                            .usingElementComparator(String.CASE_INSENSITIVE_ORDER)
                                            .containsExactlyInAnyOrder(
                                                    aooProducer.getName() + "\n" + mainTenant.getName(),
                                                    uoProducer1.getName() + " - " + aooProducer.getName() + "\n" + mainTenant.getName(),
                                                    uoProducer2.getName() + "\n" + mainTenant.getName()
                                            );
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica campo Realizzato da con nome AOO")
    Stream<DynamicTest> aooNameInConsumerPurposeTemplateDetailsContractTests() {
        Tenant consumer = Tenant.COMANDO_VVF_DI_RIETI;
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .createPurposeTemplate(consumer, PurposeTemplateState.PUBLISHED);
        PurposeTemplate purposeTemplate = entityStore.getLastOrThrow(PurposeTemplate.class);

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(ConsumerPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>("Verifica campo Realizzato da: " + consumer.getName(),
                                page -> {
                                },
                                page -> Assertions.assertThat(page.createdByTenantName().read())
                                        .as("Campo Realizzato da")
                                        .isEqualToIgnoringCase(tenantNameWithHierarchy(consumer, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica campo Realizzato da con nome UO sotto AOO")
    Stream<DynamicTest> uoUnderAooNameInConsumerPurposeTemplateDetailsContractTests() {
        Tenant consumer = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .createPurposeTemplate(consumer, PurposeTemplateState.PUBLISHED);
        PurposeTemplate purposeTemplate = entityStore.getLastOrThrow(PurposeTemplate.class);

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(ConsumerPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>("Verifica campo Realizzato da: " + consumer.getName(),
                                page -> {
                                },
                                page -> Assertions.assertThat(page.createdByTenantName().read())
                                        .as("Campo Realizzato da")
                                        .isEqualToIgnoringCase(tenantNameWithHierarchy(
                                                consumer, Tenant.COMANDO_VVF_DI_RIETI, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica campo Realizzato da con nome UO sotto ente principale")
    Stream<DynamicTest> uoUnderMainTenantNameInConsumerPurposeTemplateDetailsContractTests() {
        Tenant consumer = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;
        interopJourney
                .withConsumer(consumer, UserRole.ADMIN)
                .createPurposeTemplate(consumer, PurposeTemplateState.PUBLISHED);
        PurposeTemplate purposeTemplate = entityStore.getLastOrThrow(PurposeTemplate.class);

        return webContractValidator
                .as(User.getTenantAdmin(consumer), consumer)
                .on(ConsumerPurposeTemplateDetailsPage.class, purposeTemplate.getId().toString())
                .tests(Stream.of(
                        new WebScenario<>("Verifica campo Realizzato da: " + consumer.getName(),
                                page -> {
                                },
                                page -> Assertions.assertThat(page.createdByTenantName().read())
                                        .as("Campo Realizzato da")
                                        .isEqualToIgnoringCase(tenantNameWithHierarchy(consumer, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Modale richiesta di archiviazione con delegante AOO")
    @ResourceLock(PRODUCER_DELEGATION_LOCK)
    Stream<DynamicTest> archivingRequestModalWithAooUoNamesContractTests() {
        Tenant delegate = Tenant.COMUNE_DI_MILANO;
        Tenant producer = Tenant.COMANDO_VVF_DI_RIETI;
        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney.createProducerDelegation(ProducerDelegationCreationCommand.builder()
                .delegator(producer)
                .delegate(delegate)
                .eServiceRef(eService.getRef())
                .targetState(DelegationState.ACTIVE)
                .build());

        return webContractValidator
                .as(User.getTenantAdmin(delegate), delegate)
                .on(EServiceViewPage.class,
                        eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString()
                )
                .tests(Stream.of(
                        new WebScenario<>("Nome del delegante: " + producer.getName(),
                                EServiceViewPage::openArchivingConfirmationDialog,
                                page -> Assertions.assertThat(
                                                page.archivingConfirmationDialog().messageContent().read())
                                        .as("Nome sub unità nella conferma di richiesta di archiviazione")
                                        .containsIgnoringCase(tenantNameWithHierarchy(producer, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Modale richiesta di archiviazione con delegante UO sotto AOO")
    @ResourceLock(PRODUCER_DELEGATION_LOCK)
    Stream<DynamicTest> archivingRequestModalWithUoUnderAooNameContractTests() {
        Tenant delegate = Tenant.COMUNE_DI_MILANO;
        Tenant producer = Tenant.COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI;
        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney.createProducerDelegation(ProducerDelegationCreationCommand.builder()
                .delegator(producer)
                .delegate(delegate)
                .eServiceRef(eService.getRef())
                .targetState(DelegationState.ACTIVE)
                .build());

        return webContractValidator
                .as(User.getTenantAdmin(delegate), delegate)
                .on(EServiceViewPage.class,
                        eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString()
                )
                .tests(Stream.of(
                        new WebScenario<>("Nome del delegante: " + producer.getName(),
                                EServiceViewPage::openArchivingConfirmationDialog,
                                page -> Assertions.assertThat(
                                                page.archivingConfirmationDialog().messageContent().read())
                                        .as("Nome sub unità nella conferma di richiesta di archiviazione")
                                        .containsIgnoringCase(tenantNameWithHierarchy(
                                                producer, Tenant.COMANDO_VVF_DI_RIETI, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Modale richiesta di archiviazione con delegante UO sotto ente principale")
    @ResourceLock(PRODUCER_DELEGATION_LOCK)
    Stream<DynamicTest> archivingRequestModalWithUoUnderMainTenantNameContractTests() {
        Tenant delegate = Tenant.COMUNE_DI_MILANO;
        Tenant producer = Tenant.UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI;
        interopJourney
                .withProducer(producer, UserRole.ADMIN)
                .createEService(EServiceDescriptorState.PUBLISHED);
        EService eService = entityStore.getLastOrThrow(EService.class);
        interopJourney.createProducerDelegation(ProducerDelegationCreationCommand.builder()
                .delegator(producer)
                .delegate(delegate)
                .eServiceRef(eService.getRef())
                .targetState(DelegationState.ACTIVE)
                .build());

        return webContractValidator
                .as(User.getTenantAdmin(delegate), delegate)
                .on(EServiceViewPage.class,
                        eService.getId().toString(),
                        eService.getActiveDescriptor().getId().toString()
                )
                .tests(Stream.of(
                        new WebScenario<>("Nome del delegante: " + producer.getName(),
                                EServiceViewPage::openArchivingConfirmationDialog,
                                page -> Assertions.assertThat(
                                                page.archivingConfirmationDialog().messageContent().read())
                                        .as("Nome sub unità nella conferma di richiesta di archiviazione")
                                        .containsIgnoringCase(tenantNameWithHierarchy(producer, Tenant.MINISTERO_DELL_INTERNO))
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica icona info per attributo esteso da ente principale")
    Stream<DynamicTest> extendedAttributeInfoIconForAooUoContractTests() {
        Tenant mainTenant = Tenant.MINISTERO_DELL_INTERNO;
        String ipaAttributeName = "Ministero dell'Interno";

        return webContractValidator
                .as(User.getTenantAdmin(mainTenant), mainTenant)
                .on(TenantDataAndAttributesPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica icona info per attributo esteso da ente principale",
                                page -> {
                                },
                                page -> {
                                    TenantDataAndAttributesPage.CertifiedAttributeItem attribute =
                                            page.certifiedAttributeItems().stream()
                                            .filter(item -> ipaAttributeName.equals(item.name().read()))
                                            .findFirst()
                                            .orElseThrow(() -> new AssertionError("Attributo certificato " + ipaAttributeName + " non trovato"));
                                    Assertions.assertThat(attribute.extendedAttributeInfoIcon().exists(FindPolicy.PRESENT))
                                            .as("Icona info attributo esteso per " + ipaAttributeName)
                                            .isTrue();
                                }
                        )
                ));
    }

    @TestFactory
    @DisplayName("Verifica badge per attributo esteso a sub unità")
    Stream<DynamicTest> extendedAttributeBadgeForAooUoContractTests() {
        Tenant subTenant = Tenant.COMANDO_VVF_DI_RIETI;
        String ipaAttributeName = "Ministero dell'Interno";

        return webContractValidator
                .as(User.getTenantAdmin(subTenant), subTenant)
                .on(TenantDataAndAttributesPage.class)
                .tests(Stream.of(
                        new WebScenario<>("Verifica badge per attributo esteso a sub unità",
                                page -> {
                                },
                                page -> {
                                    TenantDataAndAttributesPage.CertifiedAttributeItem attribute =
                                            page.certifiedAttributeItems().stream()
                                                    .filter(item -> ipaAttributeName.equals(item.name().read()))
                                                    .findFirst()
                                                    .orElseThrow(() -> new AssertionError("Attributo certificato " + ipaAttributeName + " non trovato"));
                                    Assertions.assertThat(attribute.extendedAttributeBadge().exists(FindPolicy.PRESENT))
                                            .as("Badge Attributo esteso per " + ipaAttributeName)
                                            .isTrue();
                                }
                        )
                ));
    }

    private static String tenantNameWithHierarchy(Tenant tenant, Tenant... parentTenants) {
        return Stream.concat(Stream.of(tenant), Stream.of(parentTenants))
                .map(Tenant::getName)
                .collect(Collectors.joining(" - "));
    }

    private static void assertAooUoNamesInColumnBrowsingResultsTable(
            Table table, Pagination pagination, int columnIndex, String columnName,
            Tenant mainTenant, Tenant aooTenant, Tenant uoTenant1, Tenant uoTenant2) {

        // uoTenant1 è atteso come una UO sotto AOO
        // uoTenant2 è atteso come una UO sotto Ente principale

        Map<String, Boolean> foundValues = new LinkedHashMap<>();
        foundValues.put(aooTenant.getName() + "\n" + mainTenant.getName(), false);
        foundValues.put(uoTenant1.getName() + " - " + aooTenant.getName() + "\n" + mainTenant.getName(), false);
        foundValues.put(uoTenant2.getName() + "\n" + mainTenant.getName(), false);

        while (true) {
            for (TableRow row : table.tBody().rows()) {
                String cellText = row.cellComponents().get(columnIndex).get().orElseThrow().getText();
                for (Map.Entry<String, Boolean> expected : foundValues.entrySet()) {
                    if (!expected.getValue() && expected.getKey().equalsIgnoreCase(cellText)) {
                        expected.setValue(true);
                    }
                }
                if (!foundValues.containsValue(false)) {
                    return;
                }
            }
            // TODO: In questo tipo di tabella non ci sono filtri e va scorsa tutta, ma un'ottimizzazione
            // consiste nel cercare in prima pagina e poi ultima, poi seconda, poi penultima, ecc.
            // Attualmente si parte dalla prima pagina fino all'ultima, ma impiega un tempo troppo grande.
            if (!pagination.exists(FindPolicy.PRESENT) || !pagination.hasNext()) {
                break;
            }
            pagination.nextBtn().click();
        }

        List<String> missingValues = foundValues.entrySet().stream()
                .filter(expected -> !expected.getValue())
                .map(Map.Entry::getKey)
                .toList();
        Assertions.fail("Valori attesi non trovati nella colonna %s: %s", columnName, missingValues);
    }
}
