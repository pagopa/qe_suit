package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.interop.web.purpose.infrastructure.page.component.consumer_purpose_base.ConsumerPurposeCreateBase;
import it.pagopa.utils.async.PollingUtils;


@Url("${interop.web.base-url}/fruizione/finalita/crea")
public interface ConsumerPurposeCreateWithoutTemplatePage extends Page, ConsumerPurposeCreateBase {

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Page did not load within the expected time"
        );
    }

}