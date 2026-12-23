package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/**
 * Sezione "Informazioni generali" della pagina di creazione portachiavi/client,
 * ancorata semanticamente ai campi {@code #name} e {@code #description}.
 */
public interface ProducerKeychainGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//input[@id='name']")
    TextField nameInput();

    @XPath(".//textarea[@id='description']")
    TextField descriptionInput();
}

