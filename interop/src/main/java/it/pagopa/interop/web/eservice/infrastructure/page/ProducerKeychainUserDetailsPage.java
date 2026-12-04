package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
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

    @XPath(".//a[contains(@class, 'MuiButton-root') and contains(@href, '/erogazione/portachiavi/')]")
    Link backToMembersLink();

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
                () -> breadcrumbs().exists(FindPolicy.VISIBLE)
                        // TODO review this comment : this is the as-is in dev environment as it was asked;
                        //  in collaudo it is "Gestisci utente del portachiavi", thus it may cause some problems during tests
                        && "Erogazione/Portachiavi erogatore/Gestisci portachiavi/Gestisci utente"
                        .equals(breadcrumbs().getPath())
                        && pageTitle().get(FindPolicy.VISIBLE).isPresent()
                        && !pageTitle().read().isBlank()
                        && generalInfoSection().exists(FindPolicy.VISIBLE),
                isLoaded -> isLoaded,
                "ProducerKeychainUserDetailsPage not loaded"
        );
    }
}

