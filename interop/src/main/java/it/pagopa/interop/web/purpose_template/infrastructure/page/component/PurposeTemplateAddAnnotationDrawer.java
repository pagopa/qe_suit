package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.utils.async.PollingUtils;

public interface PurposeTemplateAddAnnotationDrawer extends Component {

    @XPath(".//h6[normalize-space()='Aggiungi annotazioni']")
    Label title();

    @XPath(".//p[contains(normalize-space(), 'Fornisci all’utilizzatore indicazioni')]")
    Label description();

    @XPath(".//p[starts-with(normalize-space(), 'Domanda:')]")
    Label questionLabel();

    @XPath(".//*[@id='annotation.text']")
    TextField annotationField();

    @XPath(".//button[normalize-space()='Aggiungi']")
    Button addButton();

    @XPath(".//button[@aria-label='close' or contains(@class, 'MuiIconButton-root')]")
    Button closeButton();

    default void awaitOpened() {
        PollingUtils.pollUntil(
                () -> title().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Add annotation drawer did not open"
        );
    }

    default void awaitClosed() {
        PollingUtils.pollUntil(
                () -> exists(FindPolicy.VISIBLE),
                visible -> !visible,
                "Add annotation drawer did not close"
        );
    }
}

