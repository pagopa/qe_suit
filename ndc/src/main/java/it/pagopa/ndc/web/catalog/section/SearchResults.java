package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.ndc.web.catalog.component.SemanticAssetCard;

import java.util.List;

/**
 * Result cards, "Mostra più risultati" and the empty state.
 * The root is the region named "Risultati della ricerca" in the AS-IS portal: to check on collaudo.
 */
@XPath(".//*[@aria-label='Risultati della ricerca']")
public interface SearchResults extends Component {

    List<SemanticAssetCard> cards();

    /** A link ?offset=N that also works without JavaScript (WI-2). */
    @XPath(".//*[self::button or self::a][normalize-space()='Mostra più risultati']")
    Link showMoreButton();

    @XPath(".//*[normalize-space()='Nessun risultato trovato'][not(*[normalize-space()='Nessun risultato trovato'])]")
    Label noResultsTitle();

    /** "Nessun risultato trovato per il termine …". */
    @XPath(".//*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')]"
            + "[not(*[starts-with(normalize-space(),'Nessun risultato trovato per il termine')])]")
    Label noResultsMessage();

    default List<String> cardTitles() {
        return cards().stream().map(card -> card.title().read().trim()).toList();
    }
}
