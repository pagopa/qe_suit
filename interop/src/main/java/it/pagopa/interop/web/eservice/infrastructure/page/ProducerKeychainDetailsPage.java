package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AddUsersToKeychainDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.KeychainAddPublicKeyDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.KeychainMembersTabSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.KeychainPublicKeysTabSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/portachiavi/${keychainId}")
public interface ProducerKeychainDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//a[contains(@class, 'MuiButton-root') and normalize-space()='Torna ai tuoi portachiavi']")
    Link backToKeychainsLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//button[normalize-space()='Elimina' and not(ancestor::table)]")
    Button deleteKeychainButton();

    Tabs tabs();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    KeychainMembersTabSection membersTab();

    @XPath(".//div[@role='tabpanel' and not(@hidden)]")
    KeychainPublicKeysTabSection publicKeysTab();

    AddUsersToKeychainDrawer addUsersDrawer();

    KeychainAddPublicKeyDrawer addPublicKeyDrawer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Erogazione/Portachiavi erogatore/Gestisci portachiavi".equals(breadcrumbs().getPath())
                        && pageTitle().exists(FindPolicy.VISIBLE)
                        && !pageTitle().read().isBlank(),
                isLoaded -> isLoaded,
                "ProducerKeychainDetailsPage not loaded"
        );
    }
}

