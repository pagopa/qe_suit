package it.pagopa.send.deliverypa.infrastructure;

import it.pagopa.send.common.infrastructure.RandomNumericGenerator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.*;
import it.pagopa.send.common.legal_notification.infrastructure.factory.LegalNotificationCreationCommandFactory;
import it.pagopa.send.common.legal_notification.infrastructure.factory.LegalNotificationRequestFactory;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.api.NotificationPriceV23Api;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.api.SenderReadB2BApi;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.*;
import lombok.RequiredArgsConstructor;
import org.instancio.Instancio;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.instancio.Select.field;

@Component
@RequiredArgsConstructor
public class DeliveryExternalB2BPaRequestFactory {

    private static final String SHA256 = "jezIVxlG1M1woCSUngM6KipUN3/p8cG5RMIPnuEanlE=";
    private static final String CREDITOR_TAX_ID = "77777777777";

    private final LegalNotificationRequestFactory legalRequestFactory;
    private final LegalNotificationCreationCommandFactory commandFactory;
    private final DeliveryExternalPaLegalNotificationMapper b2bMapper;
    private final DeliveryExternalB2BPADocumentPreloader documentPreloader;
    private final CurrentUserSession currentUserSession;

    // 18 cifre: ausiliaria "3" + IUV di 17 cifre, come i notice code pagoPA reali
    public String noticeCode() {
        return "3" + RandomNumericGenerator.generate(17);
    }

    // ---------- payload ----------

    /**
     * preloadIdx è solo una chiave di correlazione tra richiesta e risposta per quella singola
     * chiamata: nessun formato specifico richiesto, quindi lo genera Instancio invece di un
     * letterale fisso, evitando che due chiamate nello stesso run condividano lo stesso idx.
     */
    public List<PreLoadRequest> preLoadRequest() {
        return new PreLoadRequestList(List.of(Instancio.of(PreLoadRequest.class)
                .set(field(PreLoadRequest::getContentType), "application/pdf")
                .set(field(PreLoadRequest::getSha256), SHA256)
                .create()));
    }

    // il tipo degli elementi sopravvive all'erasure solo se sta nella firma di una classe concreta
    public static class PreLoadRequestList extends java.util.ArrayList<PreLoadRequest> {
        public PreLoadRequestList(java.util.Collection<PreLoadRequest> items) {
            super(items);
        }
    }

    public PaymentEventsRequestPagoPa paymentEventsRequestPagoPa(String noticeCode) {
        return new PaymentEventsRequestPagoPa().addEventsItem(new PaymentEventPagoPa()
                .noticeCode(noticeCode)
                .creditorTaxId(CREDITOR_TAX_ID)
                .paymentDate(OffsetDateTime.now().toString())
                .amount(100));
    }

    public PaymentEventsRequestF24 paymentEventsRequestF24(String iun, String recipientTaxId) {
        return new PaymentEventsRequestF24().addEventsItem(new PaymentEventF24()
                .iun(iun)
                .paymentDate(OffsetDateTime.now().toString())
                .recipientTaxId(recipientTaxId)
                .recipientType("PF")
                .amount(100));
    }

    public NewNotificationRequestV26 newNotificationRequest(User sender, User recipient) {
        return build(sender, recipient, null);
    }

    /** Come sopra, con un avviso pagoPA e il suo PDF allegato; noticeCode scelto dal chiamante. */
    public NewNotificationRequestV26 newNotificationRequestWithPagoPa(User sender, User recipient, String noticeCode) {
        return build(sender, recipient, noticeCode);
    }

    private NewNotificationRequestV26 build(User sender, User recipient, String noticeCode) {
        currentUserSession.setUser(sender);   // l'api-key del preload si risolve da qui
        LegalNotificationCreationRequest request = new LegalNotificationCreationRequest();

        LegalNotificationCreationCommand command = commandFactory
                .forExplicitRecipients(sender, Map.of(recipient, Map.of(
                        "physicalAddress_address", "Via@ok_890",
                        "physicalAddress_municipality", "COLLELUNGO",
                        "physicalAddress_province", "TR",
                        "physicalAddress_zip", "05010",
                        "pagoPA_number", "0",     // niente GPD: il pagamento si aggiunge qui sotto
                        "F24_number", "0")))
                .subject("Contract test");

        legalRequestFactory.applyPreliminaryData(request, command);
        command.getRecipients().forEach(spec -> {
            ResolvedRecipient resolved = legalRequestFactory.resolveRecipient(spec);
            request.addRecipient(noticeCode == null ? resolved : withPagoPa(resolved, noticeCode));
        });
        if (noticeCode != null) {
            request.pagoPaIntMode(PagoPaIntMode.ASYNC);   // come nella request di esempio
        }

        request.document(preloadedRef())
                .senderDenomination(sender.getOrganization())
                .senderTaxId(sender.getTaxId());

        return b2bMapper.toB2BRequest(request);
    }

    private ResolvedRecipient withPagoPa(ResolvedRecipient r, String noticeCode) {
        ResolvedPagoPaPayment payment = new ResolvedPagoPaPayment(noticeCode, CREDITOR_TAX_ID, preloadedRef());
        return new ResolvedRecipient(r.type(), r.taxId(), r.denomination(),
                r.physicalAddress(), r.digitalDomicile(), List.of(payment));
    }

    private DocumentRef preloadedRef() {
        PreloadedDocument doc = documentPreloader.preloadTestPdf("doc-" + UUID.randomUUID());
        return new DocumentRef(doc.key(), doc.versionToken(), doc.sha256(), "application/pdf");
    }

    // ---------- path e query param ----------

    public Map<String, Object> notificationRequestStatusQuery(String requestId) {
        return Map.of(SenderReadB2BApi.RetrieveNotificationRequestStatusV26Oper.NOTIFICATION_REQUEST_ID_QUERY,
                requestId);
    }

    public Map<String, Object> sentNotificationPath(String iun) {
        return Map.of(SenderReadB2BApi.RetrieveSentNotificationV29Oper.IUN_PATH, iun);
    }

    public Map<String, Object> sentNotificationDocumentPath(String iun) {
        return Map.of(
                SenderReadB2BApi.RetrieveSentNotificationDocumentOper.IUN_PATH, iun,
                SenderReadB2BApi.RetrieveSentNotificationDocumentOper.DOC_IDX_PATH, 0);
    }

    public Map<String, Object> sentNotificationAttachmentPath(String iun) {
        return Map.of(
                SenderReadB2BApi.RetrieveSentNotificationAttachmentOper.IUN_PATH, iun,
                SenderReadB2BApi.RetrieveSentNotificationAttachmentOper.RECIPIENT_IDX_PATH, 0,
                SenderReadB2BApi.RetrieveSentNotificationAttachmentOper.ATTACHMENT_NAME_PATH, "PAGOPA");
    }

    public Map<String, Object> sentNotificationAttachmentQuery() {
        return Map.of(SenderReadB2BApi.RetrieveSentNotificationAttachmentOper.ATTACHMENT_IDX_QUERY, 0);
    }

    public Map<String, Object> notificationPricePath(String noticeCode) {
        return Map.of(
                NotificationPriceV23Api.RetrieveNotificationPriceV23Oper.PA_TAX_ID_PATH, CREDITOR_TAX_ID,
                NotificationPriceV23Api.RetrieveNotificationPriceV23Oper.NOTICE_CODE_PATH, noticeCode);
    }
}