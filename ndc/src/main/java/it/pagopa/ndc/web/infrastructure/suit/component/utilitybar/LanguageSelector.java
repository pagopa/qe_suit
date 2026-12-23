package it.pagopa.ndc.web.infrastructure.suit.component.utilitybar;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

public interface LanguageSelector extends Component {

    @XPath(".//*[self::a or self::button][normalize-space(.)='IT']")
    Label selectedLanguage();

    @XPath(".//*[self::a or self::button][normalize-space(.)='IT']")
    Toggle toggle();

    @XPath(".//*[self::a or self::button][normalize-space(.)='IT' or normalize-space(.)='EN' or normalize-space(.)='DE' or normalize-space(.)='ES' or normalize-space(.)='PT' or normalize-space(.)='FR']")
    List<Label> languageOptions();

    @XPath(".//a[normalize-space(.)='EN' or normalize-space(.)='DE' or normalize-space(.)='ES' or normalize-space(.)='PT' or normalize-space(.)='FR']")
    List<Link> languages();

    default void open() {
        toggle().click();
    }

    default boolean isOpen() {
        return toggle().get()
                .map(element -> "true".equalsIgnoreCase(element.getAttributes().get("aria-expanded")))
                .orElse(false);
    }

    interface Toggle extends Component, Clickable {
    }
}
