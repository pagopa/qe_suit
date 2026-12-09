package it.pagopa.interop.web.notification.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/notifiche")
public interface NotificationPage extends Page {

    @XPath(".//h4")
    Label title();

    @XPath(".//h4/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label subtitle();

    @XPath(".//button[normalize-space(text()) = 'Gestisci notifiche']")
    Button manageNotifications();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = title().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Organization certifier attribute page did not load within the expected time"
        );
    }
}
