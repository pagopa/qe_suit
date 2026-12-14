package it.pagopa.send.web.helpdesk.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;

/**
 * AppBar dell'Helpdesk: menu di navigazione a sinistra, "PagoPA S.p.A." al centro, profilo e logout a destra. Menu,
 * profilo e logout sono icone senza testo.
 */
@XPath("//header")
public interface HelpdeskHeader extends Component {

    @XPath(".//*[@id=\"menu\"]")
    Button menuButton();

    // testo al centro dell'AppBar, non un'immagine
    @XPath(".//p")
    Readable<String> logo();

    @XPath(".//*[@id=\"profile\"]")
    Button profileButton();

    @XPath(".//*[@id=\"logout\"]")
    Button logoutButton();

    @Override
    default void assertLoaded() {}
}
