package it.pagopa.ndc.web.catalog.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.bootstrap.Checkbox;
import it.pagopa.infrastructure.suit.component.bootstrap.Dropdown;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Catalogue filter (type, Contributore NDC, category): a dropdown of checkboxes with an (i) help.
 * The root is resolved by the page from the visible filter label.
 *
 * <p>Ticking an option only changes the toggle text (e.g. "2 Strumenti selezionati"): the search starts with
 * "Applica" or Enter in the keyword field (WI-2).</p>
 */
public interface FilterDropdown extends Dropdown {

    /** The (i) control whose accessible name is the help text of the filter. */
    @XPath(".//*[self::a or self::button][@aria-label][not(@aria-expanded)]")
    Link infoTooltip();

    @XPath(".//label[.//input[@type='checkbox']]")
    List<Checkbox> options();

    /** Opens the dropdown first: closed, the options are hidden and cannot be read. */
    default List<String> optionNames() {
        open();
        return options().stream().map(Checkbox::read).toList();
    }

    default void toggleOptions(String... names) {
        open();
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
