package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;

@Url("${interop.web.producer-e-service-list}")
public interface ProducerEServiceListPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1[normalize-space(.)='I miei e-service']")
    Label pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label description();

    @XPath(".//button[normalize-space(.)='Importa']")
    Button importButton();

    @XPath("//div[contains(@class, 'MuiDrawer-root')]//*[contains(text(), 'Puoi caricare solo file con estensione')]")
    Label importFormatsHint();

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
