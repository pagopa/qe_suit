package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Alert;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Chip;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerPurposeDetailsGeneralInfoSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerPurposeDetailsLoadEstimateSection;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerPurposeDetailsTechnicalInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;

import java.util.HashSet;
import java.util.List;

@Url("${interop.web.base-url}/erogazione/finalita/${purposeId}")
public interface PurposeProducerDetailsPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label purposeTitle();

    @XPath(".//div[contains(@class,'MuiChip-root')]")
    Chip statusChip();

    @XPath(".//button[normalize-space()='Sospendi']")
    Button suspendButton();

    @XPath(".//*[@role='alert']")
    List<Alert> alerts();

    @XPath(".//section[.//h2[normalize-space()='Informazioni generali']]")
    ProducerPurposeDetailsGeneralInfoSection generalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='Specifiche tecniche finalità']]")
    ProducerPurposeDetailsTechnicalInfoSection technicalInfoSection();

    @XPath(".//section[.//h2[normalize-space()='Stima di chiamate API']]")
    ProducerPurposeDetailsLoadEstimateSection loadEstimateSection();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = purposeTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Purpose Producer Details page did not load within the expected time"
        );
    }
}

