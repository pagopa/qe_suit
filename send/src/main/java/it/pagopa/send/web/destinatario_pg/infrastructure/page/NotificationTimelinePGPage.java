package it.pagopa.send.web.destinatario_pg.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.pagopa.infrastructure.suit.component.Button;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.send.web.notification_details.infrastructure.page.timeline.TimelineComponent;
import org.assertj.core.api.Assertions;

/**
 * {@code {baseUrl}/notifiche/<IUN>/dettaglio/timeline}
 * Pagina "Stato della notifica" della persona giuridica: la cronologia degli stati di una notifica.
 * Si apre da "Vai al dettaglio" della sezione "Stato della notifica" del dettaglio ({@link NotificationDetailPGPage})
 * oppure direttamente dall'URL, con lo IUN della notifica come parametro.
 * L'assertLoaded verifica che la pagina sia caricata, cioè il titolo. Breadcrumb ed eventi sono verificati da
 * {@code WebNotificationTimelinePGContractTest}.
 */
@Url("${url.notifiche.persona-giuridica.notifiche-dettaglio-timeline}")
public interface NotificationTimelinePGPage extends Page {

    String TITLE = "Stato della notifica SEND";

    // breadcrumb: "In arrivo per <impresa>" > oggetto della notifica > "Stato della notifica"

    @XPath("//*[@data-testid=\"breadcrumb-root-button\"]")
    Readable<String> notificationsBreadcrumb();

    @XPath("//*[@data-testid=\"breadcrumb-subject-button\"]")
    Readable<String> notificationBreadcrumb();

    @XPath("//*[@data-testid=\"breadcrumb-root-button\"]/ancestor::ol/li[last()]")
    Readable<String> currentBreadcrumb();

    @XPath("//main//h1")
    Readable<String> title();

    // stato di ogni evento della cronologia, dal più recente
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]/ul/li/div[2]/div/div[1]")
    Readable<String> eventStatuses();

    // evento più vecchio, in fondo alla cronologia: il deposito della notifica, presente da quando è accettata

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

    // attestazione di avvenuto accesso del destinatario: il testo che contiene il link cita l'avvenuto accesso
    // ("...download dell'attestazione di avvenuto accesso." nel portale SEND, nell'etichetta del link altrimenti)
    @XPath("//*[@data-testid=\"NotificationEventsTimeline\"]//*[@data-testid=\"download-legalfact\"][contains(normalize-space(..),\"avvenuto accesso\")]")
    Button recipientAccessLegalFact();

    // stati della cronologia, con la stessa struttura di quella della PA
    TimelineComponent timeline();

    @Override
    default void assertLoaded() {
        title().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(TITLE));
    }
}
