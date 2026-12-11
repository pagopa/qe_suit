package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.additional_info_form.AdditionalInfoForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.general_data_form.GeneralDataForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.technical_specs_form.TechnicalSpecsForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.threshold_attribute_form.ThresholdAndAttributeForm;
import it.pagopa.interop.web.eservice.infrastructure.suit.page.ProducerEServiceSummaryPage;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

import static org.assertj.core.api.Assertions.assertThat;

@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}/modifica")
public interface EServiceEditPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    GeneralDataForm generalDataForm();

    ThresholdAndAttributeForm thresholdAndAttributeForm();

    TechnicalSpecsForm technicalSpecsForm();

    AdditionalInfoForm additionalInfoForm();

    ProducerEServiceSummaryPage summaryPage();

    EServicePublishThankYouPage publishThankYouPage();

    @XPath(".//button[normalize-space()='Salva bozza e prosegui']")
    Button saveDraftButton();

    default void saveDraftAndProceed() {
        saveDraftButton().click();
    }

    default void assertDraftGeneralDataEditable() {
        assertLoaded();
        assertThat(breadcrumbs().get(Gettable.FindPolicy.VISIBLE))
                .as("E-service edit page breadcrumbs are visible")
                .isPresent();
        assertThat(breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs")
                .containsExactly("Erogazione", "I miei e-service", "Modifica e-service");

        GeneralDataForm form = generalDataForm();
        assertThat(form.aboutEServiceSection().eServiceNameInput().get(Gettable.FindPolicy.CLICKABLE))
                .as("Draft e-service name is editable")
                .isPresent();
        assertThat(form.saveDraftButton().get(Gettable.FindPolicy.CLICKABLE))
                .as("Draft e-service can be saved")
                .isPresent();
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> breadcrumbs().getLastItemText().equals("Modifica e-service")
                        && !pageTitle().read().isBlank(),
                isLoaded -> isLoaded,
                "EService edit page did not load within the expected time"
        );
    }
}
