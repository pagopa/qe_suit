package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposeFromTemplateEditPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposePublishThankYouPage;
import it.pagopa.interop.web.eservice.infrastructure.page.ConsumerPurposeSummaryPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeDetailsPage;
import it.pagopa.interop.web.purpose.infrastructure.page.ConsumerPurposeEditPage;
import it.pagopa.interop.web.purpose.infrastructure.page.component.consumer_purpose_base.ConsumerPurposeCreateBase;
import org.assertj.core.api.Assertions;


@Url("${interop.web.base-url}/fruizione/finalita/crea")
public interface ConsumerPurposeCreateWithoutTemplatePage extends Page, ConsumerPurposeCreateBase {

    ConsumerPurposeEditPage editPage();

    ConsumerPurposeFromTemplateEditPage fromTemplateEditPage();

    ConsumerPurposeSummaryPage summaryPage();

    ConsumerPurposePublishThankYouPage publishThankYouPage();

    ConsumerPurposeDetailsPage detailsPage();

    @Override
    default void assertLoaded() {
        Assertions.assertThat(breadcrumbs().items().stream().map(Readable::read).toList())
                .as("Breadcrumbs")
                .containsExactly("Fruizione", "Finalità inoltrate", "Crea finalità");
        pageTitle().readAndAssert("Crea finalità");
    }

}