package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.PageSize;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.TextField;

/**
 * Sezione del tab "Chiavi pubbliche" nella pagina di dettaglio portachiavi erogatore.
 */
public interface KeychainPublicKeysTabSection extends Component {

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addPublicKeyButton();

    @XPath(".//div[contains(@class, 'MuiTextField-root')]//input")
    TextField userFilterInput();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table publicKeysTable();

    @XPath(".//*[contains(@class, 'MuiAlert-message') or (contains(@class, 'MuiTypography-root') and contains(normalize-space(), 'chiav'))]")
    Label emptyStateLabel();

    PageSize rowsPerPageSelector();

    @XPath(".//nav[@aria-label='pagination navigation']")
    Pagination pagination();
}

