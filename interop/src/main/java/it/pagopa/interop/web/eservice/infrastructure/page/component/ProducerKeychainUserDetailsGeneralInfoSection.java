package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

/**
 * Sezione "Informazioni generali" della pagina di dettaglio utente di un portachiavi erogatore.
 */
@XPath(".//section[contains(@class, 'MuiPaper-root') and .//h2[normalize-space()='Informazioni generali']]")
public interface ProducerKeychainUserDetailsGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[normalize-space()='Permessi su PDND Interoperabilità']")
    Label productRoleLabel();

    @XPath(".//p[normalize-space()='Permessi su PDND Interoperabilità']/following::span[1]")
    Label productRoleValue();

    @XPath(".//button[contains(normalize-space(), 'Vai alla lista delle chiavi associate all’utente')]")
    Button userKeysLinkButton();
}

