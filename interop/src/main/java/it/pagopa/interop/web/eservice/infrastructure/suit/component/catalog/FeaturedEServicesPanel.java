package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Pagination;

import java.util.List;

/**
 * Pannello della tab "In evidenza" del catalogo e-service.
 * Contiene la griglia degli e-service in evidenza e la sezione "Esempi pratici" (casi d'uso).
 */
public interface FeaturedEServicesPanel extends Component {

    String USE_CASES_TITLE = "Esempi pratici";
    String USE_CASES_DESCRIPTION = "Esplora una raccolta di casi d'uso e scopri come gli e-service aiutano gli enti a semplificare processi e rispondere a bisogni reali.";
    // Stato vuoto "In evidenza": testo ancorato all'inizio del messaggio, la parte finale può contenere un link
    String NO_SUGGESTIONS_TITLE = "Qui troverai gli e-service suggeriti";
    String NO_SUGGESTIONS_FRAGMENT = "Per ora non ci sono suggerimenti da mostrarti";
    String BTN_GO_TO_ESERVICE = "Vai all'e-service";
    // Errore di caricamento dei casi d'uso
    String USE_CASES_ERROR_TITLE = "Gli esempi pratici di uso degli e-service non sono disponibili";
    String USE_CASES_ERROR_FRAGMENT = "Al momento non riusciamo a caricare esempi";
    String SUGGESTIONS_HINT_FRAGMENT = "Intanto puoi esplorare gli e-service suggeriti";

    //----------ERRORE CASI D'USO---------
    @XPath(".//*[normalize-space()='" + USE_CASES_ERROR_TITLE + "']")
    Label useCasesErrorTitle();

    // Selettori assoluti sul nodo di testo diretto: come lo stato vuoto, il messaggio può essere fuori dal tabpanel
    @XPath("(//main//*[text()[contains(normalize-space(.), '" + USE_CASES_ERROR_FRAGMENT + "')]])[1]")
    Label useCasesErrorMessage();

    @XPath("(//main//*[text()[contains(normalize-space(.), '" + SUGGESTIONS_HINT_FRAGMENT + "')]])[1]")
    Label suggestionsHint();

    //----------STATO VUOTO (card fuori dal tabpanel, selettori assoluti)---------
    @XPath("//span[contains(@class, 'MuiCardHeader-title')][normalize-space()='" + NO_SUGGESTIONS_TITLE + "']")
    Label noSuggestionsTitle();

    @XPath("//div[contains(@class, 'MuiCardContent-root')]/p[starts-with(normalize-space(), '" + NO_SUGGESTIONS_FRAGMENT + "')]")
    Label noSuggestionsMessage();

    // Link "Vai all'e-service" delle card degli e-service in evidenza (le card dei casi d'uso non lo hanno)
    String GO_TO_ESERVICE_LINK_XPATH = ".//a[normalize-space()=\"" + BTN_GO_TO_ESERVICE + "\"]";

    @XPath(GO_TO_ESERVICE_LINK_XPATH)
    List<Label> goToEServiceLinks();

    // Binding singolo e lazy per exists(PRESENT): evita l'attesa di una collezione non vuota.
    @XPath(GO_TO_ESERVICE_LINK_XPATH)
    Label goToEServiceLink();

    // Stack con griglia come figlio diretto: le griglie interne alle card dei casi d'uso sono figlie di CardContent
    @XPath(".//div[contains(@class, 'MuiStack-root')][./div[contains(@class, 'MuiGrid-container')]]")
    EServiceGridSection eServicesSection();

    // Selettore assoluto: con "In evidenza" vuoto la sezione è fuori dal tabpanel
    @XPath("(//main//div[contains(@class, 'MuiStack-root')][./h6[normalize-space()='" + USE_CASES_TITLE + "']])[1]")
    UseCasesSection useCasesSection();

    interface EServiceGridSection extends Component {

        List<EServiceCatalogCard> cards();

        Pagination pagination();
    }

    interface UseCasesSection extends Component {

        @XPath("./h6")
        Label title();

        @XPath("./p")
        Label description();

        List<UseCaseCard> cards();

        Pagination pagination();
    }
}
