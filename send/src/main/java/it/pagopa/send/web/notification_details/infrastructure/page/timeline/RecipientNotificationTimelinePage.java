package it.pagopa.send.web.notification_details.infrastructure.page.timeline;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;

import java.util.List;

/**
 * Elementi comuni alla pagina "Stato della notifica" del cittadino ({@code NotificationTimelinePFPage}) e dell'impresa
 * ({@code NotificationTimelinePGPage}): la cronologia e il download delle attestazioni.
 * <p>
 * L'{@link Url} non è risolta: questa interfaccia non viene mai bindata direttamente, solo le sue implementazioni
 * concrete lo sono, ciascuna con la propria URL reale.
 */
@Url("about:blank")
public interface RecipientNotificationTimelinePage extends Page {

    // stati della cronologia, con la stessa struttura di quella della PA
    TimelineComponent timeline();

    // attestazioni di tutti gli eventi; la dichiarazione di annullamento ha lo stesso data-testid
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\" or @data-testid=\"download-legalfact-micro\"][not(contains(normalize-space(),\"annullamento\"))]")
    List<Button> legalFactDownloadButtons();

    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\" or @data-testid=\"download-legalfact-micro\"][not(contains(normalize-space(),\"annullamento\"))]")
    Component anyLegalFactDownloadButton();

    // "Documento non disponibile perché la notifica SEND è stata annullata.", mostrato al posto del download
    @XPath("//*[@role=\"alert\"][starts-with(@aria-label,\"Documento non disponibile\")]")
    Component documentUnavailableAlert();

    @XPath("//*[@role=\"alert\"][starts-with(@aria-label,\"Documento non disponibile\")]//button")
    Button documentUnavailableAlertCloseButton();

    // attestazione di avvenuto accesso del destinatario: il testo che contiene il link cita l'avvenuto accesso
    // ("...download dell'attestazione di avvenuto accesso." nel portale SEND, nell'etichetta del link altrimenti)
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\" or @data-testid=\"download-legalfact-micro\"][contains(normalize-space(..),\"avvenuto accesso\")]")
    Button recipientAccessLegalFact();
}
