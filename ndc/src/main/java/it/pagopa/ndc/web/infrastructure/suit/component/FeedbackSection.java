package it.pagopa.ndc.web.infrastructure.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.bootstrap.Alert;
import it.pagopa.infrastructure.suit.component.bootstrap.Button;
import it.pagopa.infrastructure.suit.component.bootstrap.RadioButton;

import java.util.List;

@XPath("//section[@id='feedback-block']")
public interface FeedbackSection extends Component {

    @XPath(".//legend")
    Label title();

    @XPath(".//p[contains(concat(' ', normalize-space(@class), ' '), ' main-txt ')]")
    Label description();

    @XPath(".//input[@id='feedback-si']/following-sibling::label")
    RadioButton yesOption();

    @XPath(".//input[@id='feedback-no']/following-sibling::label")
    RadioButton noOption();

    @XPath(".//div[@id='feedback-grazie-msg']")
    Alert successMessage();

    @XPath(".//div[@id='feedback-cf7-wrap']")
    FeedbackDetails details();

    interface FeedbackDetails extends Component {

        @XPath(".//form[contains(concat(' ', normalize-space(@class), ' '), ' wpcf7-form ')]/p[normalize-space(.)='La tua opinione per noi è importante: aiutaci a offrirti i contenuti di cui hai bisogno.']")
        Label description();

        @XPath(".//div[contains(concat(' ', normalize-space(@class), ' '), ' name-surname ')]//label")
        Label reasonQuestion();

        @XPath(".//select[@aria-required='true']/option[not(@disabled) and not(@hidden)]")
        List<Label> reasonOptions();

        @XPath(".//input[@type='submit' and @value='Invia']")
        Button submitButton();
    }
}
