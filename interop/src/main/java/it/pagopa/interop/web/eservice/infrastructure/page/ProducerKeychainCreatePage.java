package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AddUsersToKeychainDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/portachiavi/crea")
public interface ProducerKeychainCreatePage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//a[contains(@class, 'MuiButton-root') and contains(@href, '/erogazione/portachiavi')]")
    Link backToKeychainsLink();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2 and .//*[@id='name'] and .//*[@id='description']]")
    ProducerKeychainGeneralInfoSection generalInfoSection();

    @XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2 and .//table[contains(@class, 'MuiTable-root')]]")
    ProducerKeychainMembersSection membersSection();

    AddUsersToKeychainDrawer addUsersDrawer();

    @XPath(".//form//button[@type='submit']")
    Button createButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Erogazione/Portachiavi erogatore/Crea portachiavi".equals(breadcrumbs().getPath())
                        && "Crea portachiavi".equals(pageTitle().read()),
                isLoaded -> isLoaded,
                "ProducerKeychainCreatePage not loaded"
        );
    }
}

