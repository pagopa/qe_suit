package it.pagopa.ndc.web.infrastructure.suit.component.utilitybar;

import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

public interface LanguageSelector extends Component, Clickable {

    Label selectedLanguage();

    List<Link> languages();


    default boolean isOpen() {
        return !languages().isEmpty();
    }
}
