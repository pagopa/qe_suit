package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Drawer;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Switch;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.utils.async.PollingUtils;

@XPath("//div[contains(@class, 'MuiDrawer-root') and @role='presentation' and not(@aria-hidden='true')]")
public interface UpdatePartyMailDrawer extends Drawer {

    @Override
    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label drawerTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')][1]")
    Label drawerSubtitle();

    @XPath(".//input[@id='contactEmail']")
    TextField contactEmailInput();

    @XPath(".//textarea[@id='description' and not(@aria-hidden='true')]")
    TextField descriptionInput();

    @XPath(".//input[@name='enabledTenantNotificationConfigEmail']/ancestor::span[contains(@class, 'MuiSwitch-root')][1]")
    Switch notificationSwitch();

    @XPath(".//*[@id='enabledTenantNotificationConfigEmail-label']")
    Label notificationSwitchLabel();

    @XPath(".//div[contains(@class, 'MuiAlert-root') and @role='alert']")
    Alert mailChangeAlert();

    @XPath(".//button[contains(@class, 'MuiButton-contained')]")
    Button submitButton();

    default void awaitOpened() {
        PollingUtils.pollUntil(
                () -> this.exists(FindPolicy.VISIBLE) && drawerTitle().exists(FindPolicy.VISIBLE),
                opened -> opened,
                "UpdatePartyMailDrawer did not open within the expected time"
        );
    }

    default void awaitClosed() {
        PollingUtils.pollUntil(
                () -> !this.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "UpdatePartyMailDrawer did not close within the expected time"
        );
    }
}
