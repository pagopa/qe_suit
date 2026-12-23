package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

@XPath(".")
public interface Footer extends Component {

    @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' foot-txt ')]")
    Label description();

    @XPath(".//a[contains(@href, 'github.com/teamdigitale/dati-semantic-wordpress')]")
    Link repository();

    @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' oxy-slide-menu ')]")
    List<FooterMenu> menus();

    FeedbackSection feedbackSection();

    ProjectInformationSection projectInformationSection();

    default FooterMenu menu(String title) {
        return menus().stream()
                .filter(menu -> menu.title().read().equals(title))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Footer menu not found: " + title
                ));
    }
}
