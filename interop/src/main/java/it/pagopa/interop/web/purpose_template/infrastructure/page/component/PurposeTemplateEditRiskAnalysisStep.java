package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

public interface PurposeTemplateEditRiskAnalysisStep extends Component {

    @XPath(".//h2[normalize-space()='Analisi del rischio']")
    Label sectionTitle();

    @XPath(".//p[contains(normalize-space(), 'Le domande del questionario varieranno')]")
    Label sectionDescription();

    @XPath(".//*[normalize-space()='Trattamento dati personali']")
    Label personalDataTitle();

    @XPath(".//span[contains(normalize-space(), 'Hai dichiarato di')]")
    Label personalDataContent();

    @XPath(".//div[@role='alert']")
    Alert personalDataWarningAlert();

    @XPath(".//label[.//input[starts-with(@name, 'assignToTemplateUsers.')]]")
    List<Label> assignToUsersSwitchLabels();

    @XPath(".//button[normalize-space()='Aggiungi annotazioni']")
    List<Button> addAnnotationButtons();

    @XPath(".//button[@type='button' and normalize-space()='Indietro']")
    Button backButton();

    @XPath(".//button[normalize-space()='Salva bozza e prosegui']")
    Button saveDraftAndContinueButton();

    @XPath("//div[contains(@class, 'MuiDrawer-paper')]")
    PurposeTemplateAddAnnotationDrawer addAnnotationDrawer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> sectionTitle().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Purpose Template Edit Step 3 (risk analysis) did not load"
        );
    }
}

