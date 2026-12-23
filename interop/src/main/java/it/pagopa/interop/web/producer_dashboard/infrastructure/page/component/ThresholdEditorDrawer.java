package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Drawer;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/** D9: edit the per-consumer and total daily-call thresholds. */
@XPath("//*[contains(@class, 'MuiDrawer-root') and .//*[normalize-space(text())='Modifica soglie di chiamate API']]")
public interface ThresholdEditorDrawer extends Drawer {

    @XPath(".//input[@id = //label[contains(normalize-space(.), 'per fruitore')]/@for]")
    TextField dailyCallsPerConsumerInput();

    @XPath(".//input[@id = //label[contains(normalize-space(.), 'total')"
            + " and not(contains(normalize-space(.), 'fruitore'))]/@for]")
    TextField dailyCallsTotalInput();

    @XPath(".//button[normalize-space(.)='Salva modifiche']")
    Button saveButton();
}
