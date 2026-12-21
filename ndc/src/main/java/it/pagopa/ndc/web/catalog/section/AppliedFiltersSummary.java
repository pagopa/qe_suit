package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.ndc.web.catalog.component.ActiveFilterChip;

import java.util.List;

/**
 * "Filtri applicati": one chip per applied value and "Rimuovi tutti i filtri" (WI-2).
 * Removing a chip, or all of them, searches again at once and keeps sort and view.
 */
@XPath(".//*[normalize-space()='Filtri applicati']"
        + "/ancestor::*[.//*[normalize-space()='Nessuna selezione effettuata.' or normalize-space()='Rimuovi tutti i filtri']][1]")
public interface AppliedFiltersSummary extends Component {

    /** Heading for screen readers only (Confluence part 1, section 6). */
    @XPath(".//*[self::h2 or self::h3 or self::h4][normalize-space()='Filtri applicati']")
    Label heading();

    @XPath(".//*[normalize-space()='Nessuna selezione effettuata.'][not(*[normalize-space()='Nessuna selezione effettuata.'])]")
    Label noFiltersMessage();

    /**
     * Chips in a list right after the heading. The list must come before the results count, otherwise with no
     * filters the list of the sort menu would match.
     */
    @XPath(".//*[normalize-space()='Filtri applicati']/following::ul[1][following::*[@role='status'][contains(normalize-space(),'Risultati')]]/li")
    List<ActiveFilterChip> chips();

    @XPath(".//*[self::button or self::a][normalize-space()='Rimuovi tutti i filtri']")
    Button removeAllFiltersButton();

    default List<String> chipTexts() {
        return chips().stream().map(ActiveFilterChip::read).toList();
    }
}
