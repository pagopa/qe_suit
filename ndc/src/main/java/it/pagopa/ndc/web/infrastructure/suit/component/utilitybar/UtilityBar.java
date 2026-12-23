package it.pagopa.ndc.web.infrastructure.suit.component.utilitybar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.ndc.web.infrastructure.suit.component.navigationbar.NavBarMenu;

import java.util.List;

public interface UtilityBar extends Component {

    @XPath(".//*[normalize-space(.)='e' and not(*)]")
    Label text();

    @XPath(".//a[contains(@href, 'innovazione.gov.it') or contains(@href, 'istat.it')]")
    List<Link> links();

    @XPath(".//nav[@aria-label='Risorse esterne']")
    NavBarMenu navBar();

    // Bootstrap markup: .//div[contains(concat(' ', normalize-space(@class), ' '), ' dropdown ')][.//a[normalize-space(.)='IT'] and .//a[normalize-space(.)='EN']]
    @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' etm-language-switcher-container ')]")
    LanguageSelector languageSelector();
}
