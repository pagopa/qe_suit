package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.attribute.infrastructure.component.CertifiedAttributeGroup;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

@Url("${interop.web.base-url}/erogazione/e-service/${eserviceId}/${descriptorId}")
public interface EServiceViewPage extends Page {

    @XPath(".//h1")
    Label pageTitle();

    Breadcrumbs breadcrumbs();

    @XPath("//h3[contains(., 'Attributi Certificati')]/ancestor::section/div[contains(@class, 'MuiBox-root')]/div[contains(@class, 'MuiStack-root')]")
    List<CertifiedAttributeGroup> certifiedAttributeGroups();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "EService view page did not load within the expected time"
        );
    }
}
