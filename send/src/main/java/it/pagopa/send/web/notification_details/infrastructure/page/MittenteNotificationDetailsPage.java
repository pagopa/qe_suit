package it.pagopa.send.web.notification_details.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.send.web.notification_details.infrastructure.page.component.NotificationDetailsDrawer;
import it.pagopa.send.web.notification_details.infrastructure.suit.NotificationDetailsPage;
import it.pagopa.send.web.notification_details.infrastructure.page.section.MittenteNotificationStatusSection;
import it.pagopa.send.web.notification_details.infrastructure.page.section.MittenteAttachmentSection;
import it.pagopa.send.web.notification_details.infrastructure.page.section.MittentePaymentSection;
import it.pagopa.send.web.notification_details.infrastructure.page.section.MittenteNotificationSummarySection;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineDetailsPage;

import org.assertj.core.api.Assertions;

import java.util.List;
import java.util.Optional;

/**
 * {@code {baseUrl}/dashboard/:iun/dettaglio}
 * Pagina di dettaglio di una notifica inviata dalla PA: riepilogo con l'IUN come titolo, documenti allegati, pulsante
 * "Annulla notifica" (solo per gli amministratori), stato della notifica e sezione "Dettaglio della notifica".
 * "Vai al dettaglio" del riepilogo apre il pannello con tutti i dati della notifica.
 * Testi e stato iniziale sono verificati da {@code WebNotificationDetailPaContractTest}.
 */
@Url("${url.notifiche.mittente.dashboard}/${iun}/dettaglio")
public interface MittenteNotificationDetailsPage extends NotificationDetailsPage {

    @XPath("//*[@id=\"title-of-page\"]")
    Readable<String> breadcrumbs();

    @XPath("//*[@id=\"notificationsTable.body.row\"]/td[7]/button")
    Readable<String> alertMessage();

    @XPath("//*[@data-testid=\"breadcrumb-root-button\"]")
    Readable<String> notificationsBreadcrumb();

    @XPath("//*[@data-testid=\"breadcrumb-root-button\"]/ancestor::ol/li[last()]")
    Readable<String> currentBreadcrumb();

    @XPath("//*[@data-testid=\"cancelNotificationBtn\"]")
    Button cancelNotificationButton();

    // "Annulla notifica" del dialog di conferma "Vuoi annullare la notifica?"
    @XPath("//*[@data-testid=\"cancel-notification-modal\"]//*[@data-testid=\"modalCloseAndProceedBtnId\"]")
    Button confirmCancelNotificationButton();

    // titolo della sezione "Dettaglio della notifica" con l'avviso di avvenuta ricezione
    @XPath("//*[@data-testid=\"aarDownload\"]//h2")
    Readable<String> notificationDetailSectionTitle();

    // avvisi di avvenuta ricezione della sezione "Dettaglio della notifica", uno per destinatario
    @XPath("//*[@data-testid=\"aarDownload\"]//button[@data-testid=\"documentButton\"]")
    List<Button> aarButtons();

    // etichette degli avvisi di avvenuta ricezione ("Avviso di avvenuta ricezione - nome (codice fiscale)"): il pulsante
    // ha solo l'icona, il testo è accanto
    @XPath("//*[@data-testid=\"aarDownload\"]//*[@data-testid=\"aarBox\"]//p")
    List<Readable<String>> aarLabels();

    @XPath("//*[@data-testid=\"notificationDetailsDrawer\"]")
    NotificationDetailsDrawer notificationDetailsDrawer();

    // pagina "Stato della notifica" aperta con "Vai al dettaglio" della sezione di stato
    @XPath("//main")
    TimelineDetailsPage notificationTimeline();

    @Override
    MittenteNotificationSummarySection notificationSummarySection();

    @Override
    MittentePaymentSection paymentSection();

    @Override
    MittenteAttachmentSection attachmentSection();

    @Override
    MittenteNotificationStatusSection notificationStatusSection();

    Optional<OneTrustBanner> oneTrustBanner();

    @Override
    default void assertLoaded() {
        oneTrustBanner().ifPresent(OneTrustBanner::acceptIfShown);
        notificationSummarySection().iunHeader().readAndAssert(h -> Assertions.assertThat(h).isNotBlank());
    }

}