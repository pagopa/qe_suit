package it.pagopa.interop.web.eservice_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Table;
import it.pagopa.infrastructure.suit.component.mui.TextField;

public interface ProducerEServiceTemplateTenantsTab extends Component {

    @XPath(".//div[contains(@class, 'MuiPaper-root')]")
    Label emptyStateCard();

    @XPath(".//label[normalize-space()='Cerca per erogatore']/following::input[1]")
    TextField searchProducerInput();

    @XPath(".//label[normalize-space()='Stato istanza']")
    Label instanceStateFilterLabel();

    @XPath(".//table")
    Table instancesTable();
}

