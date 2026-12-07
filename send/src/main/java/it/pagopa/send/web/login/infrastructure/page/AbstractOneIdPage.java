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
            // il provider di test ha cambiato id più volte: si accettano tutte le varianti viste
            @XPath("//*[@id=\"spid-select-https://idp.uat.oneid.pagopa.it\"]|//*[@id=\"https://idp.uat.oneid.pagopa.it\"]"
                    + "|//*[@id=\"xx_testenv2\"]|//*[@id=\"spid-select-xx_testenv2\"]")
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
        // il banner può essere ancora in dissolvenza: va atteso, altrimenti il suo sfondo copre "Entra con SPID"
        oneTrustBanner().ifPresent(OneTrustBanner::acceptWhenVisible);
        authArea().spidButton().click();
        // il banner può comparire dopo "Entra con SPID" e coprire il dialog dei provider
            oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        authArea().providerDialog().selectFakeProvider();
        loginForm().loginWith(user);
    }
}
