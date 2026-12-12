package it.pagopa.send.bff.legal_notification.infrastructure;

import it.pagopa.send.common.infrastructure.RandomNumericGenerator;
import it.pagopa.send.generated.openapi.clients.bff.model.NewNotificationRequestV26;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationAttachmentBodyRef;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationAttachmentDigests;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationDocument;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationFeePolicy;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationPhysicalAddress;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationRecipientV24;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationStatusV26;
import it.pagopa.send.generated.openapi.clients.bff.model.PreLoadRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Richieste valide delle operazioni di {@code api-external-pn-bff-pa-notifications.yaml}, punto di partenza
 * dei contract test di fuzzing. I valori sono statici e fittizi ma formalmente corretti: IUN, codice fiscale
 * del destinatario e documento non devono esistere.
 */
@Component
public class BffNotificationRequestFactory {

    private static final String IUN = "ABCD-EFGH-IJKL-202612-M-1";
    private static final String TAX_ID = "RSSMRA85T10A562S";
    /** Mittente {@code COMUNE_1}, uguale in tutti gli ambienti. */
    private static final String SENDER_DENOMINATION = "Comune di Palermo";
    private static final String SENDER_TAX_ID = "80016350821";
    private static final String PDF_SHA256 = "QMW3M9DiHFOp5A+m653wG7aJi4QvXxO9QttWJMKpfdA=";
    private static final String PDF_CONTENT_TYPE = "application/pdf";

    /**
     * Invio di una notifica senza pagamenti a un destinatario PF con indirizzo fisico. Numero di protocollo e
     * {@code idempotenceToken} cambiano a ogni richiesta: una coppia gia' inviata risponde 409.
     */
    public NewNotificationRequestV26 newNotificationRequest() {
        return new NewNotificationRequestV26()
                .idempotenceToken(UUID.randomUUID().toString())
                .paProtocolNumber("9" + RandomNumericGenerator.generate(13))
                .subject("SUIT contract test BFF notifiche mittente")
                ._abstract("Abstract della notifica")
                .addRecipientsItem(new NotificationRecipientV24()
                        .recipientType(NotificationRecipientV24.RecipientTypeEnum.PF)
                        .taxId(TAX_ID)
                        .denomination("Mario Rossi")
                        .physicalAddress(new NotificationPhysicalAddress()
                                .at("Presso")
                                .address("Via@ok_890")
                                .addressDetails("scala b")
                                .zip("05010")
                                .municipality("COLLELUNGO")
                                .municipalityDetails("Cosenza")
                                .province("TR")
                                .foreignState("ITALIA")))
                .addDocumentsItem(new NotificationDocument()
                        .digests(new NotificationAttachmentDigests().sha256(PDF_SHA256))
                        .contentType(PDF_CONTENT_TYPE)
                        .ref(new NotificationAttachmentBodyRef()
                                .key("PN_NOTIFICATION_ATTACHMENTS-00000000000000000000000000000000.pdf")
                                .versionToken("v1")))
                .notificationFeePolicy(NotificationFeePolicy.FLAT_RATE)
                .physicalCommunicationType(NewNotificationRequestV26.PhysicalCommunicationTypeEnum.REGISTERED_LETTER_890)
                .senderDenomination(SENDER_DENOMINATION)
                .senderTaxId(SENDER_TAX_ID)
                .taxonomyCode("010202N")
                .paFee(BigDecimal.ZERO)
                .vat(BigDecimal.ZERO)
                .pagoPaIntMode(NewNotificationRequestV26.PagoPaIntModeEnum.NONE);
    }

    /**
     * Preload di un documento PDF: un solo elemento (lo spec ne ammette da 1 a 15).
     */
    public PreLoadRequests preloadRequest() {
        PreLoadRequests requests = new PreLoadRequests();
        requests.add(new PreLoadRequest()
                .preloadIdx("doc-0")
                .contentType(PDF_CONTENT_TYPE)
                .sha256(PDF_SHA256));
        return requests;
    }

    /**
     * Body del preload, un array JSON. Lista tipizzata e non {@code List<PreLoadRequest>}: il fuzzing e le
     * {@code TargetExpression} ricavano il tipo degli elementi dalla classe del payload, che per un
     * {@code List} generico si perde per erasure.
     */
    public static class PreLoadRequests extends ArrayList<PreLoadRequest> {
    }

    /**
     * Query di ricerca delle notifiche inviate: tutti i filtri dello spec, tranne {@code nextPagesKey}, che
     * richiede una chiave restituita da una ricerca precedente. Lo stato e' un enum, cosi' che il fuzzing
     * generi anche il valore fuori dominio. In una {@link LinkedHashMap}: le {@code TargetExpression}
     * selezionano i parametri con {@code query.get(nome)}, che richiede una mappa simulabile.
     */
    public Map<String, Object> searchQueryParams() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("startDate", now.minus(30, ChronoUnit.DAYS).toString());
        query.put("endDate", now.plus(1, ChronoUnit.DAYS).toString());
        query.put("recipientId", TAX_ID);
        query.put("status", NotificationStatusV26.ACCEPTED);
        query.put("iunMatch", IUN);
        query.put("size", 10);
        return query;
    }
}
