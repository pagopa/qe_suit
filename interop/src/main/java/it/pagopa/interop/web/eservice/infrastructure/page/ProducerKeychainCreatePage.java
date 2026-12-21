package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.interop.web.eservice.infrastructure.page.component.AddUsersToKeychainDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/erogazione/portachiavi/crea")
public interface ProducerKeychainCreatePage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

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
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Producer Keychain Create page did not load within the expected time"
        );
    }
}

