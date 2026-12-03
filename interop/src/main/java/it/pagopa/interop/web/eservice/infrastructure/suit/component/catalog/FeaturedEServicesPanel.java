package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Pagination;

import java.util.List;

/**
 * Pannello della tab "In evidenza" del catalogo e-service.
 * Contiene la griglia degli e-service in evidenza e la sezione "Esempi pratici" (casi d'uso).
 */
public interface FeaturedEServicesPanel extends Component {

    String USE_CASES_TITLE = "Esempi pratici";
    String USE_CASES_DESCRIPTION = "Esplora una raccolta di casi d'uso e scopri come gli e-service aiutano gli enti a semplificare processi e rispondere a bisogni reali.";

    // Stack con griglia come figlio diretto: le griglie interne alle card dei casi d'uso sono figlie di CardContent
    @XPath(".//div[contains(@class, 'MuiStack-root')][./div[contains(@class, 'MuiGrid-container')]]")
    EServiceGridSection eServicesSection();

    @XPath(".//div[contains(@class, 'MuiStack-root')][./h6[normalize-space()='" + USE_CASES_TITLE + "']]")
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
