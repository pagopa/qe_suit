package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Dialog;
import it.pagopa.interop.web.attribute.infrastructure.component.CertifiedAttributeGroup;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}")
public interface EServiceViewPage extends Page {

    @XPath(".//h1")
    Readable<String> pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath("//h3[contains(., 'Attributi Certificati')]/ancestor::section/div[contains(@class, 'MuiBox-root')]/div[contains(@class, 'MuiStack-root')]")
    List<CertifiedAttributeGroup> certifiedAttributeGroups();

    @XPath(".//button[@aria-label='Apri men\u00f9 delle azioni']")
    Button actionsMenuButton();

    @XPath("//li[@role='menuitem' and normalize-space(.)='Archivia e-service']")
    Button archiveEServiceButton();

    @XPath("//div[@role='dialog' and .//*[normalize-space(.)='Richiedi archiviazione e-service']]")
    Dialog archivingConfirmationDialog();

    default void openArchivingConfirmationDialog() {
        actionsMenuButton().click();
        archiveEServiceButton().click();
    }

    @Override
    default void assertLoaded() {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(breadcrumbs().getLastItemText()).as("Breadcrumbs last item text").isEqualTo("Visualizza e-service");
            pageTitle().readAndAssert(eServiceName -> Assertions.assertThat(eServiceName).as("Page title is not blank").isNotBlank());
        });
    }
}
