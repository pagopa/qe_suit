package it.pagopa.send.deliverypa.infrastructure;



import it.pagopa.send.bff.infrastructure.DocumentPreloadService;
import it.pagopa.send.bff.infrastructure.PaGroupService;
import it.pagopa.send.common.infrastructure.RandomNumericGenerator;
import it.pagopa.send.common.legal_notification.domain.PreloadedDocument;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.api.NotificationPriceV23Api;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.api.SenderReadB2BApi;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DeliveryExternalPaRequestFactory {

    private static final String SHA256 = "jezIVxlG1M1woCSUngM6KipUN3/p8cG5RMIPnuEanlE=";
    private static final String CREDITOR_TAX_ID = "77777777777";

    private final DeliveryExternalPaDocumentPreloader documentPreloader;
    private final PaGroupService paGroupService;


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
                .paymentDate(LocalDate.now().toString())
                .recipientTaxId(recipientTaxId)
                .recipientType("PF")
                .amount(100));
    }

    public NewNotificationRequestV26 newNotificationRequest(User sender, User recipient) {
        PreloadedDocument doc = documentPreloader.preload(sender, "doc-" + UUID.randomUUID());
        return new NewNotificationRequestV26()
                .paProtocolNumber("contract-" + UUID.randomUUID())
                .subject("Contract test")
                ._abstract("Notifica generata dai contract test")
                .senderDenomination(sender.getOrganization())
                .senderTaxId(sender.getTaxId())
                //.group(paGroupService.findActiveGroupId(sender).orElse(null))
                .taxonomyCode("010202N")
                .notificationFeePolicy(NotificationFeePolicy.FLAT_RATE)
                .physicalCommunicationType(
                        NewNotificationRequestV26.PhysicalCommunicationTypeEnum.REGISTERED_LETTER_890)
                .addDocumentsItem(new NotificationDocument()
                        .digests(new NotificationAttachmentDigests().sha256(doc.sha256()))
                        .contentType("application/pdf")
                        .ref(new NotificationAttachmentBodyRef()
                                .key(doc.key()).versionToken(doc.versionToken())))
                .addRecipientsItem(new NotificationRecipientV24()
                        .recipientType(NotificationRecipientV24.RecipientTypeEnum.PF)
                        .taxId(recipient.getTaxId())
                        .denomination(recipient.getName())
                        .physicalAddress(new NotificationPhysicalAddress()
                                .address("Via@ok_890")
                                .zip("05010")
                                .municipality("COLLELUNGO")
                                .province("TR")));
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

    // il tipo degli elementi sopravvive all'erasure solo se sta nella firma di una classe concreta
    public static class PreLoadRequestList extends ArrayList<PreLoadRequest> {
        public PreLoadRequestList(Collection<PreLoadRequest> items) {
            super(items);
        }
    }

    public List<PreLoadRequest> preLoadRequest() {
        return new PreLoadRequestList(List.of(new PreLoadRequest()
                .preloadIdx("contract-test")
                .contentType("application/pdf")
                .sha256(SHA256)));
    }

    // 18 cifre: ausiliaria "3" + IUV di 17 cifre, come i notice code pagoPA reali
    public String noticeCode() {
        return "3" + RandomNumericGenerator.generate(17);
    }
}