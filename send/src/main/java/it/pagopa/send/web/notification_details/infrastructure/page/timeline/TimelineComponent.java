package it.pagopa.send.web.notification_details.infrastructure.page.timeline;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import org.assertj.core.api.Assertions;

import java.util.List;
import java.util.Optional;

/**
 * Container stabile della timeline di stato notifica: ancorato al suo {@code data-testid}, non a
 * un XPath assoluto legato a struttura/posizione della pagina. Al suo interno possono comparire
 * diverse combinazioni di card ({@link TimelineItemComponent}), anche 0..N a seconda della history
 * della notifica corrente: {@link #items()} le espone tutte senza assumere che una particolare
 * combinazione sia sempre presente.
 */
@XPath("//*[@data-testid='NotificationEventsTimeline']")
public interface TimelineComponent extends Component {

    @XPath(".//li[contains(@class,'MuiTimelineItem-root')]")
    List<TimelineItemComponent> items();

    // gruppi dei destinatari dell'intera timeline, uno per destinatario in ogni stato che ne ha
    @XPath(".//div[@data-testid='timeline-group']")
    List<TimelineItemComponent.TimelineGroupComponent> groups();

    // un gruppo qualsiasi, per sapere senza attese se la timeline ne ha
    @XPath(".//div[@data-testid='timeline-group']")
    Component anyGroup();

    // link "Attestazione opponibile a terzi: ...", sia degli stati (es. "notifica presa in carico") sia degli eventi di
    // invio nei gruppi dei destinatari (es. "notifica digitale"); escluse le ricevute (es. "Ricevuta di consegna PEC")
    @XPath(".//*[(@data-testid='download-legalfact' or @data-testid='download-legalfact-micro')"
            + " and starts-with(normalize-space(.), 'Attestazione opponibile a terzi')]")
    List<Button> legalFactButtons();

    /**
     * Gruppi dei destinatari, lista vuota se la timeline non ne ha: {@code exists} non attende i gruppi assenti, la
     * lista sì.
     */
    default List<TimelineItemComponent.TimelineGroupComponent> recipientGroups() {
        return anyGroup().exists(FindPolicy.PRESENT) ? groups() : List.of();
    }

    /** Apre i gruppi dei destinatari chiusi, così ne sono visibili gli eventi e le attestazioni. */
    default void expandGroups() {
        recipientGroups().stream()
                .filter(group -> !group.isExpanded())
                .forEach(group -> group.toggleHeader().click());
    }

    /**
     * Recupera la card per titolo esatto (es. "Invio in corso", "Depositata"), così da poter
     * limitare le verifiche successive al suo solo contenuto.
     */
    default Optional<TimelineItemComponent> itemTitled(String title) {
        return items().stream()
                // il titolo letto include "Espandi tutti" nelle card con più gruppi: si confronta lo stato
                .filter(item -> title.equals(item.statusLabel()))
                .findFirst();
    }

    @Override
    default void assertLoaded() {
        Assertions.assertThat(items()).as("Nessun elemento nella timeline").isNotEmpty();
    }
}
