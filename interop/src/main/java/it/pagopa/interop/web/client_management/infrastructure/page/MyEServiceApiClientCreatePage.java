package it.pagopa.interop.web.client_management.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.interop.web.client_management.infrastructure.page.component.ClientAddMembersDrawer;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ExitConfirmationDialog;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainMembersSection;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/gestione-client/api-e-service/crea")
public interface MyEServiceApiClientCreatePage extends Page {

    @XPath(".//a[contains(@class, 'MuiButton') and normalize-space()='Esci']")
    Link exitLink();

    @XPath("//div[@role='dialog']")
    ExitConfirmationDialog exitConfirmationDialog();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//div[@data-testid='page-container-header']/following-sibling::p[contains(@class, 'MuiTypography-body1')]")
    Label pageDescription();

    @XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2 and .//*[@id='name'] and .//*[@id='description']]")
    ProducerKeychainGeneralInfoSection generalInfoSection();

    @XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2 and .//table[contains(@class, 'MuiTable-root')]]")
    ProducerKeychainMembersSection membersSection();

    ClientAddMembersDrawer addMembersDrawer();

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
                "MyEServiceApiClientCreatePage did not load within the expected time"
        );
    }
}
