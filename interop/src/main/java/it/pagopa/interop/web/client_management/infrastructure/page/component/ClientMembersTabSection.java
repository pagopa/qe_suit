package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Table;

public interface ClientMembersTabSection extends Component {

    @XPath(".//h6[contains(@class, 'MuiTypography-h6')]")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Label sectionDescription();

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addMemberButton();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table membersTable();
}
