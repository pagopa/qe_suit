package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.NotificationDocumentType;
import it.pagopa.send.common.user.domain.UserType;
import org.springframework.plugin.core.Plugin;

/**
 * Clicca un documento dal dettaglio della notifica, nel portale dell'utente della sessione.
 */
public interface DocumentClickStrategy extends Plugin<UserType> {

    void clickDocument(String iun, NotificationDocumentType type);
}
