package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.utils.async.PollingUtils;

public interface PurposeTemplateEditLinkedResourcesStep extends Component {


    @XPath(".//h2[normalize-space()='E-service e template e-service suggeriti per questo template']")
    Label sectionTitle();

    @XPath(".//p[contains(normalize-space(), 'Qui puoi selezionare degli e-service')]")
    Label sectionDescription();

    @XPath(".//input[@role='combobox']")
    TextField resourceAutocompleteField();

    @XPath(".//p[contains(normalize-space(), 'Puoi inserire e-service che hanno un trattamento')]")
    Label eserviceSelectionSubtitle();

    @XPath(".//button[@type='button' and normalize-space()='Salva']")
    Button saveResourceButton();

    @XPath(".//button[@type='button' and normalize-space()='Aggiungi elemento']")
    Button addElementButton();

    @XPath(".//button[@type='button' and normalize-space()='Indietro']")
    Button backButton();

    @XPath(".//button[normalize-space()='Salva bozza e prosegui']")
    Button saveDraftAndContinueButton();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> sectionTitle().exists(FindPolicy.VISIBLE),
                Boolean::booleanValue,
                "Purpose Template Edit Step 2 (linked resources) did not load"
        );
    }
}

