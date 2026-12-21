package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/**
 * Drawer laterale "Inserisci nuova chiave pubblica" nella pagina di dettaglio portachiavi erogatore.
 */
@XPath("//div[contains(@class, 'MuiDrawer-root') and @role='presentation' and not(@aria-hidden='true')]")
public interface KeychainAddPublicKeyDrawer extends Component {

    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label title();

    @XPath(".//a[normalize-space()='Leggi la guida.']")
    Link guideLink();

    @XPath(".//input[@id='name']")
    TextField nameInput();

    @XPath(".//textarea[@id='key']")
    TextField publicKeyInput();

    @XPath(".//button[@type='button' and normalize-space()='Inserisci']")
    Button insertButton();
}

