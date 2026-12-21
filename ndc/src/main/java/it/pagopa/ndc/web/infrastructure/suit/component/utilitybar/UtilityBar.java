package it.pagopa.ndc.web.infrastructure.suit.component.utilitybar;

import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.ndc.web.infrastructure.suit.component.navigationbar.NavBarMenu;

import java.util.List;

public interface UtilityBar extends Component {

    Label text();

    List<Link> links();

    NavBarMenu navBar();

    LanguageSelector languageSelector();
}
