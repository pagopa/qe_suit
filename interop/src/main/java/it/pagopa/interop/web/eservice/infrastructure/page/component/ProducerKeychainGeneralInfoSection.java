package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;

/**
 * Sezione "Informazioni generali" della pagina di creazione portachiavi/client,
 * ancorata semanticamente ai campi {@code #name} e {@code #description}.
 */
public interface ProducerKeychainGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//label[@for='name']")
    Label nameLabel();

    @XPath(".//input[@id='name']")
    TextField nameInput();

    @XPath(".//span[@id='name-infoLabel']")
    Label nameHelperText();

    @XPath(".//span[@id='name-error' and contains(@class, 'Mui-error')]")
    Label nameErrorText();

    @XPath(".//label[@for='description']")
    Label descriptionLabel();

    @XPath(".//textarea[@id='description']")
    TextField descriptionInput();

    @XPath(".//span[@id='description-infoLabel']")
    Label descriptionHelperText();

    @XPath(".//span[@id='description-error' and contains(@class, 'Mui-error')]")
    Label descriptionErrorText();
}

