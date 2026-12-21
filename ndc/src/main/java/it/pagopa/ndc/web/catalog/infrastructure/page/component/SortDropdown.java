package it.pagopa.ndc.web.catalog.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.bootstrap.Dropdown;

import java.util.List;
import java.util.NoSuchElementException;

/** "Ordina per": Rilevanza, Ultima modifica, Data creazione, Nome (A-z), Nome (Z-a). */
public interface SortDropdown extends Dropdown {

    @XPath(".//ul//a")
    List<Link> options();

    default List<String> optionNames() {
        open();
        return options().stream().map(option -> option.read().trim()).toList();
    }

    default void select(String optionName) {
        open();
        options().stream()
                .filter(option -> optionName.equals(option.read().trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Ordinamento '" + optionName + "' non presente nel menu"))
                .click();
    }
}
