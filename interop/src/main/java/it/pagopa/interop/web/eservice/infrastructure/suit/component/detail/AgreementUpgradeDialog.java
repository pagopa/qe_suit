package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Checkbox;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Dialog "Aggiornamento richiesta di fruizione" (Figma p65): il fruitore conferma di aver verificato
 * requisiti e integrazione prima di aggiornare la richiesta alla nuova versione dell'e-service.
 * Mappato da Figma senza HTML: selettori ancorati ai testi, da confermare al primo run.
 */
public interface AgreementUpgradeDialog extends Component {

    String TITLE = "Aggiornamento richiesta di fruizione";
    String WHAT_DOES_IT_MEAN = "Cosa significa?";
    String CHECK_ADMIN_FRAGMENT = "Gli amministrativi hanno verificato";
    String CHECK_TECH_API_FRAGMENT = "I tecnici hanno verificato";
    String CHECK_TECH_TEST_FRAGMENT = "I tecnici hanno testato";
    String BTN_CANCEL = "Annulla";
    String BTN_UPGRADE = "Aggiorna";

    @XPath(".//*[normalize-space()='" + TITLE + "']")
    Label title();

    // Sottotitolo con versione ed erogatore (es. "... versione 2, erogata da Comune di ...")
    @XPath(".//*[self::p or self::span][contains(normalize-space(), 'erogata da')]")
    Label subtitle();

    @XPath(".//*[normalize-space()='" + WHAT_DOES_IT_MEAN + "']")
    Label whatDoesItMeanTitle();

    @XPath(".//input[@type='checkbox']/ancestor::*[contains(@class, 'MuiCheckbox-root')][1]")
    List<Checkbox> confirmationCheckboxes();

    @XPath(".//label[contains(@class, 'MuiFormControlLabel-root')]")
    List<Label> confirmationLabels();

    @XPath(".//button[normalize-space()='" + BTN_CANCEL + "']")
    Button cancelButton();

    @XPath(".//button[normalize-space()='" + BTN_UPGRADE + "']")
    Button upgradeButton();

    default void checkAllConfirmations() {
        confirmationCheckboxes().forEach(Checkbox::check);
    }
}
