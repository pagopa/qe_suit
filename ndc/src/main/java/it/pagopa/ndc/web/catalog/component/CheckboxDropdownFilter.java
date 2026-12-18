package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Link;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Catalogue filter rendered as a dropdown of checkboxes (type, NDC contributor, category).
 * The root is resolved by the page from the visible filter label.
 *
 * <p>Ticking an option only changes the trigger text (e.g. "2 Strumenti selezionati"): the search
 * starts with "Applica" or Enter in the keyword field (WI-2).</p>
 */
public interface CheckboxDropdownFilter extends Component {

    @XPath(".//*[@aria-expanded]")
    DropdownTrigger trigger();

    /** The (i) control whose accessible name is the help text of the filter. */
    @XPath(".//*[self::a or self::button][@aria-label][not(@aria-expanded)]")
    Link infoTooltip();

    @XPath(".//label[.//input[@type='checkbox']]")
    List<FilterOption> options();

    default String selectionSummary() {
        return trigger().read();
    }

    /** Opens the dropdown first: closed, the options are hidden and cannot be read. */
    default List<String> optionNames() {
        trigger().open();
        return options().stream().map(FilterOption::read).toList();
    }

    default void toggleOptions(String... names) {
        trigger().open();
        for (String name : names) {
            options().stream()
                    .filter(option -> name.equals(option.read()))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException(
                            "Opzione '" + name + "' non presente nel filtro. Opzioni disponibili: " + optionNames()
                    ))
                    .click();
        }
    }
}
