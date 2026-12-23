package it.pagopa.interop.web.purpose.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;

public interface PurposeTemplateCatalogLinkedResourcesTab extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//h2/following::p[1]")
    Label sectionDescription();

    @XPath(".//a[normalize-space()='Link alla documentazione']")
    Link documentationLink();

    @XPath(".//input[@name='q']")
    TextField resourceNameFilter();

    @XPath(".//input[@role='combobox']")
    TextField providerFilter();

    @XPath(".//button[@type='submit' and normalize-space()='Cerca']")
    Button searchButton();

    @XPath(".//*[contains(normalize-space(),'risultat') and (self::p or self::span)]")
    Label resultsCountLabel();

    @XPath(".//table")
    Table linkedResourcesTable();

    @XPath(".//*[normalize-space()='Questa ricerca non ha prodotto risultati']")
    Label noResultsLabel();

    @XPath(".//button[normalize-space()='Modifica']")
    Button editLinkedResourcesButton();
}

