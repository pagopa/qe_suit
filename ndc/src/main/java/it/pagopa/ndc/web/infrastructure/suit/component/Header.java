package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.ndc.web.infrastructure.suit.component.navigationbar.NavBarMenu;
import it.pagopa.ndc.web.infrastructure.suit.component.utilitybar.UtilityBar;

public interface Header extends Component {

    // Bootstrap markup: (.//div[(contains(concat(' ', normalize-space(@class), ' '), ' container ') or contains(concat(' ', normalize-space(@class), ' '), ' container-fluid '))][.//a[contains(@href, 'innovazione.gov.it')]])[1]
    @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' it-header-slim-wrapper-content ')]")
    UtilityBar topBar();

    @XPath(".//*[normalize-space()='Schema' and not(./*)]")
    Label title();

    @XPath(".//*[normalize-space()='Il catalogo nazionale della semantica dei dati' and not(./*)]")
    Label subtitle();

    HeaderNavSection headerNavSection();

    @XPath("//section[contains(@class, 'it-header-sticky')]")
    interface HeaderNavSection extends Component {

        @XPath(".//div[@id='main-menu-left']//nav[@aria-label='Navigazione principale']")
        NavBarMenu leftNavBarMenu();

        @XPath(".//div[@id='main-menu-right']//nav[@aria-label='Navigazione secondaria']")
        NavBarMenu rightNavBarMenu();
    }

}
