package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;

public interface PurposeTemplateLinkedResourcesTabPanel extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body') and contains(., 'L’ente ha definito un elenco di e-service')]")
    Label sectionDescription();

    @XPath(".//a[normalize-space()='Link alla documentazione']")
    Link documentationLink();

    @XPath(".//button[normalize-space()='Modifica']")
    Button editButton();

    @XPath(".//label[normalize-space()='Nome e-service o template']/following-sibling::div//input")
    TextField resourceNameFilter();

    @XPath(".//label[normalize-space()='Cerca per erogatore']/following-sibling::div//input")
    TextField providerFilter();

    @XPath(".//button[normalize-space()='Cerca']")
    Button searchButton();

    Table resourcesTable();

    @XPath(".//*[normalize-space()='Questa ricerca non ha prodotto risultati']")
    Label noResultsLabel();

    @XPath(".//*[@role='alert']")
    Alert warningAlert();
}

