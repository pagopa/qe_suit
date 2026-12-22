package it.pagopa.send.web.notification_details.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;

import java.util.List;

/**
 * Elementi comuni al dettaglio di una notifica a valore legale del cittadino ({@code NotificationDetailsPFPage}) e
 * dell'impresa ({@code NotificationDetailPGPage}): quelli che dicono se il destinatario può ancora scaricarne gli atti e
 * pagarla, o se l'ente l'ha annullata.
 * <p>
 * L'{@link Url} non è risolta: questa interfaccia non viene mai bindata direttamente, solo le sue implementazioni
 * concrete lo sono, ciascuna con la propria URL reale.
 */
@Url("about:blank")
public interface RecipientNotificationDetailsPage extends Page {

    @XPath("//*[@data-testid=\"notificationDetailDocuments\"]//*[@data-testid=\"documentButton\"]")
    Component documentButtons();

    // gli stessi documenti, uno per uno
    @XPath("//*[@data-testid=\"notificationDetailDocuments\"]//*[@data-testid=\"documentButton\"]")
    List<Button> attachmentButtons();

    // avviso di avvenuta ricezione
    @XPath("//*[@data-testid=\"aarDownload\"]//*[@data-testid=\"documentButton\"]")
    List<Button> receiptNoticeButtons();

    // non va premuto: avvia il pagamento
    @XPath("//*[@data-testid=\"pay-button\"]")
    Button payButton();

    // "Scarica l'avviso pagoPA"
    @XPath("//*[@data-testid=\"download-pagoPA-notice-button\"]")
    Component downloadPagoPaNoticeButton();

    // "Scarica F24", uno per ogni F24
    @XPath("//*[@data-testid=\"download-f24-button\"]")
    Component downloadF24Buttons();

    // "Questa notifica è stata annullata dall'ente mittente per cui i documenti non sono più disponibili."
    @XPath("//*[@data-testid=\"cancelledAlertText\"]")
    Component notificationCancelledMessage();

    // apre la pagina "Stato della notifica"
    @XPath("//*[@data-testid=\"NotificationDetailTimeline\"]//button[normalize-space()=\"Vai al dettaglio\"]")
    Button timelineDetailsButton();
}
