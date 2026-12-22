package it.pagopa.send.web.legal_notification.infrastructure;

import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationRequest;
import it.pagopa.send.common.legal_notification.domain.ResolvedRecipient;
import it.pagopa.send.web.notification_creation.infrastructure.page.CreateNotificationPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Compila i pagamenti della procedura guidata "Invia una nuova notifica" nel portale della PA: "Posizione debitoria"
 * e, se un destinatario ha dei pagamenti, "Dettaglio posizione debitoria". Con più destinatari con pagamenti, o più
 * pagamenti dello stesso tipo, si caricherebbero gli stessi file di test più volte, che il portale non accetta.
 */
@Component
@RequiredArgsConstructor
public class WebNotificationPaymentsFiller {

    private final CreateNotificationPage createNotificationPage;

    public void fill(LegalNotificationCreationRequest request) {
        List<ResolvedRecipient> recipientsWithPayments = request.getRecipients().stream()
                .filter(recipient -> !recipient.payments().isEmpty())
                .toList();
        if (recipientsWithPayments.size() > 1) {
            throw new UnsupportedOperationException("Più destinatari con pagamenti non sono supportati sul canale Web:"
                    + " il portale non accetta lo stesso file più di una volta");
        }
        for (ResolvedRecipient recipient : recipientsWithPayments) {
            long paymentTypes = recipient.payments().stream().map(Object::getClass).distinct().count();
            if (paymentTypes < recipient.payments().size()) {
                throw new UnsupportedOperationException("Più pagamenti dello stesso tipo non sono supportati sul canale Web:"
                        + " il portale non accetta lo stesso file più di una volta");
            }
        }
        createNotificationPage.debtPositionStep().selectPaymentModels(request.getRecipients());
        createNotificationPage.continueToNextStep();
        if (!recipientsWithPayments.isEmpty()) {
            createNotificationPage.paymentDetailStep().fillFields(request.getFeePolicy(), recipientsWithPayments,
                    WebTestDocuments.document(), WebTestDocuments.f24Metadata());
            createNotificationPage.continueToNextStep();
        }
    }
}
