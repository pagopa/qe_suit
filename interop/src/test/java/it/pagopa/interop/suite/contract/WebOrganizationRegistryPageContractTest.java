package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.contract.browser.WebScenario;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.common.infrastructure.WebBrowserContractValidator;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.infrastructure.config.WebJUnitSuitConfig;
import it.pagopa.interop.web.organization_profile.infrastructure.page.OrganizationRegistryPage;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryAttributesSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryAttributesSection.AttributeSubSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryContactsSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryGeneralInfoSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.UpdatePartyMailDrawer;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.stream.Stream;

import static org.assertj.core.api.SoftAssertions.assertSoftly;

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
public class WebOrganizationRegistryPageContractTest {

    private final WebBrowserContractValidator webContractValidator;

    private static final String EXPECTED_BREADCRUMBS_PATH = "Profilo ente/Informazioni e attributi";
    private static final String EXPECTED_ATTRIBUTES_HELP_PATH_SUFFIX = "/riferimenti-tecnici/attributi";

    @Tag("work-item:QA-18872")
    @TestFactory
    Stream<DynamicTest> pageMustBeCorrectlyLoaded() {
        return webContractValidator
                .as(User.getTenantAdmin(Tenant.COMUNE_DI_MILANO), Tenant.COMUNE_DI_MILANO)
                .on(OrganizationRegistryPage.class)
                .tests(Stream.of(
                        new WebScenario<>(
                                "Organization registry page shows expected structure, static copy, buttons and contact mail drawer",
                                page -> {
                                },
                                page -> assertSoftly(softly -> {
                                    assertNavigationAndHeader(page, softly);
                                    assertGeneralInfoSection(page, softly);
                                    assertContactsSection(page, softly);
                                    assertUpdatePartyMailDrawer(page, softly);
                                    assertAttributesSection(page, softly);
                                })
                        )
                ));
    }

    private void assertNavigationAndHeader(OrganizationRegistryPage page, SoftAssertions softly) {
        page.breadcrumbs().softlyAssertOnlyMiddleItemsAreLinks();
        softly.assertThat(page.breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs should be present and in the correct order")
                .containsExactly(EXPECTED_BREADCRUMBS_PATH.split("/"));
        softly.assertThat(page.title().exists(FindPolicy.VISIBLE))
                .as("Page title should be visible")
                .isTrue();
        softly.assertThat(page.title().read())
                .as("The page title must be correct")
                .isEqualTo(Tenant.COMUNE_DI_MILANO.getName());
    }

    private void assertGeneralInfoSection(OrganizationRegistryPage page, SoftAssertions softly) {
        OrganizationRegistryGeneralInfoSection generalInfo = page.generalInfoSection();
        softly.assertThat(generalInfo.exists(FindPolicy.VISIBLE))
                .as("General info section should be visible")
                .isTrue();
        softly.assertThat(generalInfo.sectionTitle().read())
                .as("General info section title")
                .isEqualTo("Informazioni generali");

        softly.assertThat(generalInfo.onboardingDateLabel().exists(FindPolicy.VISIBLE))
                .as("Onboarding date label visible")
                .isTrue();
        softly.assertThat(generalInfo.onboardingDateLabel().read())
                .as("Onboarding date label copy")
                .isEqualTo("Data di adesione");

        softly.assertThat(generalInfo.ipaCodeLabel().exists(FindPolicy.VISIBLE))
                .as("IPA code label visible")
                .isTrue();
        softly.assertThat(generalInfo.ipaCodeLabel().read())
                .as("IPA code label copy")
                .isEqualTo("Codice IPA");
        softly.assertThat(generalInfo.ipaCodeCopyButton().exists(FindPolicy.VISIBLE))
                .as("IPA code copy button visible")
                .isTrue();
        softly.assertThat(generalInfo.ipaCodeCopyButton().isDisabled())
                .as("IPA code copy button enabled")
                .isFalse();

        softly.assertThat(generalInfo.tenantIdLabel().exists(FindPolicy.VISIBLE))
                .as("Tenant ID label visible")
                .isTrue();
        softly.assertThat(generalInfo.tenantIdLabel().read())
                .as("Tenant ID label copy")
                .isEqualTo("ID ente");
        softly.assertThat(generalInfo.tenantIdCopyButton().exists(FindPolicy.VISIBLE))
                .as("Tenant ID copy button visible")
                .isTrue();
        softly.assertThat(generalInfo.tenantIdCopyButton().isDisabled())
                .as("Tenant ID copy button enabled")
                .isFalse();
    }

    private void assertContactsSection(OrganizationRegistryPage page, SoftAssertions softly) {
        OrganizationRegistryContactsSection contacts = page.contactsSection();
        softly.assertThat(contacts.exists(FindPolicy.VISIBLE))
                .as("Contacts section should be visible")
                .isTrue();
        softly.assertThat(contacts.sectionTitle().read())
                .as("Contacts section title")
                .isEqualTo("Contatti");

        softly.assertThat(contacts.editButton().exists(FindPolicy.VISIBLE))
                .as("Edit contacts button visible")
                .isTrue();
        softly.assertThat(contacts.editButton().isDisabled())
                .as("Edit contacts button enabled")
                .isFalse();
        softly.assertThat(contacts.editButton().read())
                .as("Edit contacts button copy")
                .isEqualTo("Modifica");

        softly.assertThat(contacts.emailLabel().exists(FindPolicy.VISIBLE))
                .as("Email label visible")
                .isTrue();
        softly.assertThat(contacts.emailLabel().read())
                .as("Email label copy")
                .isEqualTo("Indirizzo email");

        softly.assertThat(contacts.courtesyEmailNotificationLabel().exists(FindPolicy.VISIBLE))
                .as("Courtesy email notification label visible")
                .isTrue();
        softly.assertThat(contacts.courtesyEmailNotificationLabel().read())
                .as("Courtesy email notification label copy")
                .isEqualTo("Ricezione mail di cortesia");

        softly.assertThat(contacts.notesLabel().exists(FindPolicy.VISIBLE))
                .as("Notes label visible")
                .isTrue();
        softly.assertThat(contacts.notesLabel().read())
                .as("Notes label copy")
                .isEqualTo("Note");

        softly.assertThat(page.updatePartyMailDrawer().exists(FindPolicy.VISIBLE))
                .as("Update party mail drawer should be closed initially")
                .isFalse();
    }

    private void assertUpdatePartyMailDrawer(OrganizationRegistryPage page, SoftAssertions softly) {
        UpdatePartyMailDrawer drawer = page.updatePartyMailDrawer();
        page.contactsSection().editButton().click();
        drawer.awaitOpened();

        try {
            softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                    .as("Update party mail drawer should be visible")
                    .isTrue();
            softly.assertThat(drawer.closeButton().exists(FindPolicy.VISIBLE))
                    .as("Drawer close button visible")
                    .isTrue();
            softly.assertThat(drawer.closeButton().isDisabled())
                    .as("Drawer close button enabled")
                    .isFalse();

            boolean hasEmail = !drawer.contactEmailInput().read().isBlank();
            String expectedTitle = hasEmail ? "Modifica email di contatto" : "Inserimento email di contatto";
            String expectedSubmitLabel = hasEmail ? "Aggiorna" : "Inserisci";

            softly.assertThat(drawer.drawerTitle().read())
                    .as("Drawer title copy")
                    .isEqualTo(expectedTitle);
            softly.assertThat(drawer.drawerSubtitle().read())
                    .as("Drawer subtitle copy")
                    .isEqualTo("L’indirizzo inserito non ha valore legale. Verrà mostrato su PDND Interoperabilità come punto di riferimento per facilitare lo scambio diretto di informazioni tra aderenti (es. richieste di supporto e chiarimento, ecc).");

            softly.assertThat(drawer.contactEmailInput().exists(FindPolicy.VISIBLE))
                    .as("Contact email TextField visible")
                    .isTrue();
            softly.assertThat(drawer.contactEmailInput().getLabelText())
                    .as("Contact email TextField label")
                    .isEqualTo("Indirizzo email ente (richiesto)");

            softly.assertThat(drawer.descriptionInput().exists(FindPolicy.VISIBLE))
                    .as("Description TextField visible")
                    .isTrue();
            softly.assertThat(drawer.descriptionInput().getLabelText())
                    .as("Description TextField label")
                    .isEqualTo("Note");
            softly.assertThat(drawer.descriptionInput().getHelperText("description-infoLabel"))
                    .as("Description TextField helper text")
                    .isEqualTo("Min 10 caratteri, max 250 caratteri");

            softly.assertThat(drawer.notificationSwitch().exists(FindPolicy.VISIBLE))
                    .as("Courtesy email notification switch visible")
                    .isTrue();
            softly.assertThat(drawer.notificationSwitchLabel().read())
                    .as("Courtesy email notification switch label")
                    .isEqualTo("Ricevi email di cortesia per l’ente attraverso questa casella");

            if (hasEmail) {
                softly.assertThat(drawer.mailChangeAlert().exists(FindPolicy.VISIBLE))
                        .as("Mail change info alert visible when email exists")
                        .isTrue();
                softly.assertThat(drawer.mailChangeAlert().isInfo())
                        .as("Mail change alert has info severity")
                        .isTrue();
                softly.assertThat(drawer.mailChangeAlert().message().read())
                        .as("Mail change info alert copy")
                        .isEqualTo("Le informazioni sull’interfaccia saranno aggiornate ma non sarà inviata una notifica a tutti gli aderenti delle modifiche apportate.");
            } else {
                softly.assertThat(drawer.mailChangeAlert().exists(FindPolicy.PRESENT))
                        .as("Mail change info alert absent when email is empty")
                        .isFalse();
            }

            softly.assertThat(drawer.submitButton().exists(FindPolicy.VISIBLE))
                    .as("Drawer submit button visible")
                    .isTrue();
            softly.assertThat(drawer.submitButton().isDisabled())
                    .as("Drawer submit button enabled")
                    .isFalse();
            softly.assertThat(drawer.submitButton().read())
                    .as("Drawer submit button copy")
                    .isEqualTo(expectedSubmitLabel);
        } finally {
            drawer.closeButton().click();
            drawer.awaitClosed();
        }

        softly.assertThat(drawer.exists(FindPolicy.VISIBLE))
                .as("Update party mail drawer should be closed after clicking close")
                .isFalse();
    }

    private void assertAttributesSection(OrganizationRegistryPage page, SoftAssertions softly) {
        OrganizationRegistryAttributesSection attributes = page.attributesSection();
        softly.assertThat(attributes.exists(FindPolicy.VISIBLE))
                .as("Attributes section should be visible")
                .isTrue();
        softly.assertThat(attributes.sectionTitle().read())
                .as("Attributes section title")
                .isEqualTo("Attributi");
        softly.assertThat(attributes.sectionDescription().read())
                .as("Attributes section description")
                .isEqualTo("Di seguito sono indicati tutti gli attributi certificati, verificati o dichiarati che il tuo Ente possiede.");

        AttributeSubSection certified = attributes.certifiedAttributesSection();
        softly.assertThat(certified.exists(FindPolicy.VISIBLE))
                .as("Certified attributes subsection visible")
                .isTrue();
        softly.assertThat(certified.title().read())
                .as("Certified attributes subsection title")
                .isEqualTo("Attributi Certificati");
        softly.assertThat(certified.description().read())
                .as("Certified attributes description")
                .isEqualTo("Sono attributi certificati da una fonte autoritativa riconosciuta.");
        assertSingleHelpLink(
                certified.descriptionLink(),
                "fonte autoritativa riconosciuta.",
                softly
        );

        AttributeSubSection verified = attributes.verifiedAttributesSection();
        softly.assertThat(verified.exists(FindPolicy.VISIBLE))
                .as("Verified attributes subsection visible")
                .isTrue();
        softly.assertThat(verified.title().read())
                .as("Verified attributes subsection title")
                .isEqualTo("Attributi Verificati");
        softly.assertThat(verified.description().read())
                .as("Verified attributes description")
                .isEqualTo("Sono attributi verificati da altre organizzazioni, con la possibilità di richiedere una verifica dall’erogatore.");
        assertSingleHelpLink(
                verified.descriptionLink(),
                "da altre organizzazioni",
                softly
        );

        AttributeSubSection declared = attributes.declaredAttributesSection();
        softly.assertThat(declared.exists(FindPolicy.VISIBLE))
                .as("Declared attributes subsection visible")
                .isTrue();
        softly.assertThat(declared.title().read())
                .as("Declared attributes subsection title")
                .isEqualTo("Attributi Dichiarati");
        softly.assertThat(declared.description().read())
                .as("Declared attributes description")
                .isEqualTo("Sono attributi dichiarati dal fruitore stesso durante la richiesta di fruizione. Non è necessaria una verifica dell’erogatore.");
        softly.assertThat(declared.descriptionLink().exists(FindPolicy.PRESENT))
                .as("Declared attributes description should have no links")
                .isFalse();
    }

    private void assertSingleHelpLink(
            Link helpLink,
            String expectedText,
            SoftAssertions softly
    ) {
        softly.assertThat(helpLink.exists(FindPolicy.VISIBLE))
                .as("Help link visible")
                .isTrue();
        softly.assertThat(helpLink.exists(FindPolicy.CLICKABLE))
                .as("Help link clickable")
                .isTrue();
        softly.assertThat(helpLink.read())
                .as("Help link text")
                .isEqualTo(expectedText);
        softly.assertThat(helpLink.getHref())
                .as("Help link href")
                .endsWith(EXPECTED_ATTRIBUTES_HELP_PATH_SUFFIX);
        helpLink.get(FindPolicy.VISIBLE).ifPresent(el ->
                softly.assertThat(el.getAttributes())
                        .as("Help link target attribute")
                        .containsEntry("target", "_blank")
        );
    }

}
