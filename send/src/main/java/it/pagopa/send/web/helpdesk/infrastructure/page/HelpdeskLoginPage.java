package it.pagopa.send.web.helpdesk.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.TextField;

/**
 * {@code {baseUrl}/login}
 * Pagina di accesso dell'Helpdesk: email e password di un utente Cognito, senza SPID né SelfCare. La sessione
 * dell'Helpdesk non si può impostare nel sessionStorage come per gli altri portali, quindi i contract test dell'Helpdesk
 * partono da qui e accedono dal form.
 */
@Url("${url.notifiche.helpdesk.login}")
public interface HelpdeskLoginPage extends Page {

    @XPath("//*[@id=\"Email\"]")
    TextField email();

    @XPath("//*[@id=\"Password\"]")
    TextField password();

    @XPath("//*[@id=\"buttonLogin\"]")
    Button loginButton();

    // card "Gestione Aggregazioni ApiKey" della home, su cui l'Helpdesk atterra dopo l'accesso
    @XPath("//*[@id=\"gestioneAggregazioniApiKey\"]")
    Card aggregatesCard();

    // pagina "Gestione Aggregazioni ApiKey", aperta dalla card della home
    @XPath("//body")
    AggregatesPage aggregates();

    /**
     * Accede con le credenziali indicate. La password è scritta senza rileggerla, per non riportarla nei messaggi di
     * errore.
     */
    default void login(String username, String userPassword) {
        email().cleanAndWriteAndAssert(username);
        password().cleanAndWrite(userPassword);
        loginButton().click();
    }

    @Override
    default void assertLoaded() {
        loginButton().assertLoaded();
    }
}
