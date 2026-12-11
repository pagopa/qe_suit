package it.pagopa.send.web.login.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;

public interface OneIdPrivacyDialog extends Component {
    // nell'IdP di test la pagina di consenso ha lo stesso URL e lo stesso pulsante "Invia" del login: si cerca nel suo form
    @XPath("//*[@id=\"consent-form\"]/div[2]/button[2]/div[2]/button[2]|" +
            "//form[@name=\"make_response\"]//button[@name=\"confirm\"]|" +
            "//*[@id=\"contain-all\"]/div/div[4]/div/form[1]/input[3]|" +
            "//*[@id=\"consent-form\"]/div[2]/button[2]")
    Clickable acceptButton();

    @XPath("//*[@id=\"consent-form\"]/div[2]/button[1]|" +
            "//form[@name=\"make_response\"]//button[@name=\"delete\"]|" +
            "//*[@id=\"contain-all\"]/div/div[4]/div/form[2]/input[3]")
    Clickable rejectButton();

    default void accept(){
        acceptButton().click();
    }

    default void reject(){
        rejectButton().click();
    }
}
