package it.pagopa.send.web.login.infrastructure.page;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.AbstractPage;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.web.login.infrastructure.page.component.OneIdLoginForm;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;

import java.util.Optional;

public interface AbstractOneIdPage extends AbstractPage {
    interface AuthArea extends Component {

        interface ProviderDialog extends Component {
            @XPath("//*[@id=\"https://idp.uat.oneid.pagopa.it\"]|//*[@id=\"xx_testenv2\"]|//*[@id=\"spid-select-xx_testenv2\"]")
            Clickable providerButton();

            default void selectFakeProvider() {
                providerButton().click();
            }
        }

        @XPath("//*[@id=\"root\"]/div/div[2]/div[1]/div/h3")
        Readable<String> header();

        @XPath("//*[@id=\"spidButton\"]")
        Clickable spidButton();

        AuthArea.ProviderDialog providerDialog();
    }

    AuthArea authArea();
    OneIdLoginForm loginForm();
    Optional<OneTrustBanner> oneTrustBanner();

    default void loginWithSpid(User user) {
        oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        authArea().spidButton().click();
        authArea().providerDialog().selectFakeProvider();
        loginForm().loginWith(user);
    }
}
