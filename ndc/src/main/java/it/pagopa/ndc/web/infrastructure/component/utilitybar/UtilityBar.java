package it.pagopa.ndc.web.infrastructure.component.utilitybar;

import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.ndc.web.infrastructure.component.navigationbar.NavBarMenu;

import java.util.List;

public interface UtilityBar extends Component {

    Label text();

    List<Link> links();

    NavBarMenu navBar();

    LanguageSelector languageSelector();
}
