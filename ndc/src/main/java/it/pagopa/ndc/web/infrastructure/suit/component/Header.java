package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.ndc.web.infrastructure.suit.component.navigationbar.NavBarMenu;
import it.pagopa.ndc.web.infrastructure.suit.component.utilitybar.UtilityBar;

public interface Header extends Component {

    @XPath(".//div[contains(@class, 'it-header-slim-wrapper-content')]")
    UtilityBar topBar();

    @XPath(".//*[normalize-space()='Schema' and not(./*)]")
    Label title();

    @XPath(".//*[normalize-space()='Il catalogo nazionale della semantica dei dati' and not(./*)]")
    Label subtitle();

    @XPath(".//nav[@aria-label='Navigazione principale']")
    NavBarMenu leftNavBarMenu();

    @XPath(".//nav[@aria-label='Navigazione secondaria']")
    NavBarMenu rightNavBarMenu();
}
