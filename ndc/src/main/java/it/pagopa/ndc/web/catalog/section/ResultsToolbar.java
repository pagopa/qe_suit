package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.ndc.web.catalog.component.DropdownTrigger;
import it.pagopa.ndc.web.catalog.component.ToggleButton;

import java.util.List;
import java.util.NoSuchElementException;

/** Bar above the results: number of results, 3 or 2 columns view and "Ordina per". */
@XPath(".//*[@role='status'][contains(normalize-space(),'Risultati')]/ancestor::*[.//*[@aria-label='Ordina risultati per']][1]")
public interface ResultsToolbar extends Component {

    @XPath(".//*[@role='status'][contains(normalize-space(),'Risultati')]")
    Label resultsCount();

    @XPath(".//button[@aria-label='Visualizza risultati su 3 colonne']")
    ToggleButton threeColumnsButton();

    @XPath(".//button[@aria-label='Visualizza risultati su 2 colonne']")
    ToggleButton twoColumnsButton();

    @XPath(".//*[@aria-label='Ordina risultati per']")
    DropdownTrigger sortMenuButton();

    /** Rilevanza, Ultima modifica, Data creazione, Nome (A-z), Nome (Z-a). */
    @XPath(".//*[@aria-label='Ordina risultati per']/following::ul[1]//a")
    List<Link> sortOptions();

    /** Number in "424 Risultati". */
    default int resultsCountValue() {
        return Integer.parseInt(resultsCount().read().replaceAll("\\D", ""));
    }

    default void sortBy(String optionName) {
        sortMenuButton().open();
        sortOptions().stream()
                .filter(option -> optionName.equals(option.read().trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ordinamento '" + optionName + "' non presente nel menu"))
                .click();
    }
}
