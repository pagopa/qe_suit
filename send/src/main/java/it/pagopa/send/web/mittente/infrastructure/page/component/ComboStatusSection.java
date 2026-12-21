package it.pagopa.send.web.mittente.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Chip;
import org.assertj.core.api.SoftAssertions;

@XPath("//div[@data-testid='NotificationDetailTimeline']")
public interface ComboStatusSection extends Component {

    @XPath(".//*[self::h2 or self::h6 or self::h5]")
    Readable<String> header();
    @XPath(".//p[contains(@class, 'MuiTypography-body2')]")
    Readable<String> description();

    @XPath(".//*[contains(@class, 'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//button[@aria-label='Vai al dettaglio dello stato della comunicazione' or contains(., 'Vai al dettaglio')]")
    Button openTimelineButton();

    @Override
    default void assertLoaded() {
        SoftAssertions softly = new SoftAssertions();
        header().readAndAssert(h -> softly.assertThat(h).as("Header Sezione Stato").isNotNull());
        statusChip().text().readAndAssert(s -> softly.assertThat(s).as("Chip Stato Comunicazione").isNotNull());
        softly.assertThatCode(() -> openTimelineButton().assertLoaded())
                .as("Pulsante Vai alla Timeline").doesNotThrowAnyException();
        softly.assertAll();
    }
}
