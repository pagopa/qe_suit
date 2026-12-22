package it.pagopa.ndc.web.infrastructure.suit.component.utilitybar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

public interface LanguageSelector extends Component, Clickable {

    @XPath(".//*[self::a or self::button][normalize-space(.)='IT']")
    Label selectedLanguage();

    @XPath(".//*[self::a or self::button][normalize-space(.)='IT']")
    Clickable toggle();

    @XPath(".//a[normalize-space(.)='IT' or normalize-space(.)='EN' or normalize-space(.)='DE' or normalize-space(.)='ES' or normalize-space(.)='PT' or normalize-space(.)='FR']")
    List<Link> languages();

    default boolean isOpen() {
        return !languages().isEmpty();
    }
}
