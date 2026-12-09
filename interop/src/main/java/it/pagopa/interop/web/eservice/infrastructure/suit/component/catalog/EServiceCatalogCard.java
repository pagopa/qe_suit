package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Chip;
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

    //----------CARD RACCOLTA (da Figma; selettori da confermare con l'HTML della card)---------
    // Chip "N E-SERVICE": numero di istanze del template nella raccolta
    @XPath(".//*[contains(@class, 'MuiChip-root')]")
    Chip collectionChip();

    @XPath(".//a[normalize-space()='" + BTN_GO_TO_COLLECTION + "']")
    Button goToCollectionButton();

    default boolean isCollection() {
        return goToCollectionButton().exists();
    }

    default int collectionSize() {
        return Integer.parseInt(collectionChip().text().read().trim().split("\\s+")[0]);
    }

    public interface Header extends Component {
        @XPath(".//div[contains(@class, 'MuiAvatar-root')]/following-sibling::div//span[contains(@class, 'MuiTypography-root')]")
        Label title();
    }

}
