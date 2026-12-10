package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.eservice.infrastructure.page.component.KeychainUserActionDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainUserDetailsGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

/**
 * Page Object per la pagina di dettaglio utente associato a un portachiavi erogatore
 * ({@code /erogazione/portachiavi/:keychainId/user/:userId}).
 */
@Url("${interop.web.base-url}/erogazione/portachiavi/${keychainId}/user/${userId}")
public interface ProducerKeychainUserDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//button[normalize-space()='Rimuovi dal portachiavi']")
    Button removeFromKeychainButton();

    @XPath(".//button[normalize-space()='Elimina']")
    Button deleteButton();

    ProducerKeychainUserDetailsGeneralInfoSection generalInfoSection();

    KeychainUserActionDialog actionDialog();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Producer Keychain User Details page did not load within the expected time"
        );

    }
}

