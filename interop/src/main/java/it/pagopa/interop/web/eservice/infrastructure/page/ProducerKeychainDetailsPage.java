package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.page.component.*;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/portachiavi/${keychainId}")
public interface ProducerKeychainDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//a[contains(@class, 'MuiButton-root') and normalize-space()='Torna ai tuoi portachiavi']")
    Link backToKeychainsLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//*[@aria-label='Apri menù delle azioni']")
    Button optionMenu();

    @XPath("//*[@id='edit']")
    Button editNameAndDescriptionButton();

    @XPath("//*[@id='delete']")
    Button deleteKeychainButton();

    @XPath("//div[@role='presentation']//div[3]//div")
    ProducerKeychainEditNameAndDescriptionSection keychainEditNameAndDescriptionSection();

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

