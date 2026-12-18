package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;


/**
 * Card della griglia del catalogo. Può rappresentare un singolo e-service ("Vai all'e-service")
 * oppure una raccolta di istanze dello stesso template (chip "N E-SERVICE" + "Vai alla raccolta").
 */
@XPath(".//*[contains(@class, 'MuiCard-root')]")
public interface EServiceCatalogCard extends Card {

    String BTN_GO_TO_ESERVICE = "Vai all'e-service";
    String BTN_GO_TO_COLLECTION = "Vai alla raccolta";

    // Link "Vai all'e-service" (renderizzato come <a> con classe MuiButton); testo esatto per non confonderlo con "Vai alla raccolta"
    @XPath(".//a[normalize-space()=\"" + BTN_GO_TO_ESERVICE + "\"]")
    Button goToEServiceButton();

    Header header();

    @XPath(".//h2")
    Label eServiceName();

    @XPath(".//p")
    Label eServiceDescription();

    //----------CARD RACCOLTA---------
    // Contatore "N E-SERVICE": ancorato al testo (elemento foglia che inizia con una cifra e contiene "e-service",
    // case-insensitive perché il maiuscolo può essere solo CSS)
    @XPath(".//*[not(*)][contains(translate(normalize-space(), 'ESRVIC', 'esrvic'), 'e-service')]"
            + "[translate(substring(normalize-space(), 1, 1), '0123456789', '') = '']")
    Label collectionCountLabel();

    @XPath(".//a[normalize-space()='" + BTN_GO_TO_COLLECTION + "']")
    Button goToCollectionButton();

    default boolean isCollection() {
        return goToCollectionButton().exists();
    }

    default int collectionSize() {
        String text = collectionCountLabel().read();
        if (text == null) {
            throw new java.util.NoSuchElementException("Contatore raccolta ('N E-SERVICE') non trovato nella card.");
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("^(\\d+)").matcher(text.trim());
        if (!matcher.find()) {
            throw new IllegalStateException("Contatore raccolta non numerico: '" + text + "'");
        }
        return Integer.parseInt(matcher.group(1));
    }

    interface Header extends Component {
        @XPath(".//div[contains(@class, 'MuiAvatar-root')]/following-sibling::div//span[contains(@class, 'MuiTypography-root')][1]")
        Label title();

        @XPath(".//div[contains(@class, 'MuiAvatar-root')]/following-sibling::div//span[contains(@class, 'MuiTypography-root')][2]")
        Label subtitle();
    }
}
