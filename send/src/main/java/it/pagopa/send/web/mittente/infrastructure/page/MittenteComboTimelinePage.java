package it.pagopa.send.web.mittente.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.send.web.mittente.infrastructure.page.component.ComboTimelineComponent;
import org.assertj.core.api.SoftAssertions;

import java.util.List;

@Url("${url.notifiche.mittente.base}/campaigns/${campaignId}/communications/${iun}/timeline")
public interface MittenteComboTimelinePage extends Page {
    @XPath("//*[@data-testid='titleBox']")
    Readable<String> title();
    @XPath("//nav[@aria-label='breadcrumbs']//li[contains(@class, 'MuiBreadcrumbs-li')]")
    List<Readable<String>> breadcrumbItems();
    ComboTimelineComponent timeline();
    @Override
    default void assertLoaded() {
        SoftAssertions softly = new SoftAssertions();
        title().readAndAssert(t -> softly.assertThat(t).as("Titolo pagina Timeline").isNotNull());
        softly.assertThatCode(() -> timeline().assertLoaded())
                .as("Caricamento Timeline Comunicazione Bonaria")
                .doesNotThrowAnyException();
        softly.assertAll();
    }
}
