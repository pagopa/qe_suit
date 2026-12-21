package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.ndc.web.catalog.component.CheckboxDropdownFilter;

/**
 * "Cerca nel catalogo": keyword field and the filters by type, Contributore NDC and category.
 * Ticking an option only changes the dropdown text; "Applica" or Enter in the keyword field applies everything (WI-2).
 */
@XPath(".//*[self::h2 or self::h3][normalize-space()='Cerca nel catalogo']/ancestor::*[.//button[normalize-space()='Applica']][1]")
public interface CatalogSearchForm extends Component {

    String TYPE_FILTER_LABEL = "Filtra per strumento semantico";
    String RIGHTS_HOLDER_FILTER_LABEL = "Filtra per titolare";
    String CATEGORY_FILTER_LABEL = "Filtra per categoria";

    @XPath(".//*[self::h2 or self::h3][normalize-space()='Cerca nel catalogo']")
    Label title();

    /** Desktop keyword field (the mobile "Affina la ricerca" dialog has its own copy). */
    @XPath(".//input[@placeholder='Inserisci una o più parole chiave']"
            + "[not(ancestor::*[@role='dialog' or @aria-modal='true' or contains(concat(' ',@class,' '),' modal ')])]")
    TextField keywordInput();

    @XPath(".//*[normalize-space()='" + TYPE_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter typeFilter();

    @XPath(".//*[normalize-space()='" + RIGHTS_HOLDER_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter rightsHolderFilter();

    @XPath(".//*[normalize-space()='" + CATEGORY_FILTER_LABEL + "']/ancestor::*[.//*[@aria-expanded]][1]")
    CheckboxDropdownFilter categoryFilter();

    @XPath(".//button[normalize-space()='Applica']")
    Button applyButton();

    default void search(String keyword) {
        keywordInput().cleanAndWrite(keyword);
        applyButton().click();
    }
}
