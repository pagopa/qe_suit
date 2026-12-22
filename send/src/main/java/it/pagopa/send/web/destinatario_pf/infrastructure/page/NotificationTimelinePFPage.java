package it.pagopa.send.web.destinatario_pf.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import org.assertj.core.api.Assertions;

import java.util.List;

/**
 * {@code {baseUrl}/notifiche/<IUN>/dettaglio/timeline}
 * Pagina "Stato della notifica SEND" del cittadino, con la timeline degli eventi di una notifica a valore legale.
 * Si apre dal pulsante "Vai al dettaglio" della sezione
 * "Stato della notifica SEND" nel dettaglio della notifica ({@link NotificationDetailsPFPage}) oppure direttamente dall'URL,
 * con lo IUN della notifica come parametro.
 * L'assertLoaded verifica che la pagina sia caricata, cioè il titolo e il breadcrumb. Breadcrumb ed eventi sono
 * verificati da {@code WebNotificationTimelinePFContractTest}.
 */
@Url("${url.notifiche.cittadino.notifiche}/${iun}/dettaglio/timeline")
public interface NotificationTimelinePFPage extends Page {

    @XPath("//*[@data-testid=\"breadcrumb-root-button\"]")
    Button notificationsBreadcrumb();

    @XPath("//*[@data-testid=\"breadcrumb-subject-button\"]")
    Button notificationBreadcrumb();

    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"dateItem\"]")
    Readable<String> eventDates();

    // labels

    @XPath("//nav[@aria-label=\"breadcrumbs\"]//p[@aria-current=\"page\"]")
    Readable<String> currentBreadcrumb();

    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]/preceding-sibling::h1")
    Readable<String> title();

    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li/div[2]/div/div[1]/span")
    Readable<String> eventTitles();

    // evento più vecchio, in fondo alla cronologia: l'accettazione della notifica, presente da quando è accettata

    @XPath("(//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li)[last()]/div[2]/div/div[1]")
    Readable<String> firstEventStatus();

    // descrizione seguita dalla data dell'evento
    @XPath("(//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li)[last()]//*[@data-testid=\"dateItem\"]/parent::*")
    Readable<String> firstEventDescription();

    @XPath("(//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li)[last()]//*[@data-testid=\"dateItem\"]")
    Readable<String> firstEventDate();

    // link per scaricare l'attestazione opponibile a terzi dell'evento
    @XPath("((//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li)[last()]//*[starts-with(@data-testid,\"download-legalfact\")])[1]")
    Readable<String> firstEventLegalFact();

    // "download dell'attestazione" di tutti gli eventi; la dichiarazione di annullamento ha lo stesso data-testid
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\"][not(contains(normalize-space(),\"dichiarazione di annullamento\"))]")
    List<Button> legalFactDownloadButtons();

    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\"][not(contains(normalize-space(),\"dichiarazione di annullamento\"))]")
    Component anyLegalFactDownloadButton();

    // "Documento non disponibile perché la notifica SEND è stata annullata.", mostrato al posto del download
    @XPath("//*[@role=\"alert\"][starts-with(@aria-label,\"Documento non disponibile\")]")
    Component documentUnavailableAlert();

    @XPath("//*[@role=\"alert\"][starts-with(@aria-label,\"Documento non disponibile\")]//button")
    Button documentUnavailableAlertCloseButton();

    // attestazione di avvenuto accesso del destinatario: il testo che contiene il link cita l'avvenuto accesso
    // ("...download dell'attestazione di avvenuto accesso." nel portale SEND, nell'etichetta del link altrimenti)
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\"][contains(normalize-space(..),\"avvenuto accesso\")]")
    Button recipientAccessLegalFact();

    // stati della cronologia, con la stessa struttura di quella della PA
    TimelineComponent timeline();

    @Override
    default void assertLoaded() {
        title().readAndAssert(h -> Assertions.assertThat(h).isEqualTo("Stato della notifica SEND"));
        notificationsBreadcrumb().assertLoaded();
    }
}
