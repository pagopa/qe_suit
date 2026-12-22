package it.pagopa.send.common.legal_notification.application;

import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.domain.CaseFileDocument;
import org.springframework.plugin.core.Plugin;

import java.util.List;

/**
 * Scarica, per il destinatario della sessione, tutti i documenti della notifica indicata: atti, avviso di avvenuta
 * ricezione e attestazioni opponibili a terzi. SEND non ha un download unico, quindi si scaricano uno per uno. Le
 * ricevute PEC sono escluse: sono XML del gestore, non attestazioni di SEND.
 * <p>
 * Aprire la notifica registra l'accesso del destinatario: si attende la sua attestazione, che arriva poco dopo. Fallisce
 * se un documento non è un PDF completo o è di un tipo non previsto.
 */
public interface DownloadCaseFileDocumentsGateway extends Plugin<Channel> {
    List<CaseFileDocument> downloadCaseFileDocuments(String iun);
}
