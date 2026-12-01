package it.pagopa.send.deliverypa.infrastructure;

import it.pagopa.send.generated.openapi.clients.delivery.model.PaymentEventsRequestPagoPa;

import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PaymentEventF24;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PaymentEventPagoPa;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PaymentEventsRequestF24;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PreLoadRequest;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class DeliveryExternalPaRequestFactory {

    private static final String SHA256 = "jezIVxlG1M1woCSUngM6KipUN3/p8cG5RMIPnuEanlE=";
    private static final String PAYMENT_SHA256 = "1QKD/Ks6BohyQ+bgMxHf9NrpNhVmGUPxRYE1aerU4JQ=";
    private static final String PA_PROTOCOL_NUMBER = "302000129071950184";
    private static final String NOTICE_CODE = "302100129072052157";
    private static final String SENDER_TAX_ID = "01199250158";
    private static final String CREDITOR_TAX_ID = "77777777777";
    private static final String RECIPIENT_TAX_ID = "CLMCST42R12D969Z";
    public List<PreLoadRequest> preLoadRequest() {

        return List.of(
                new PreLoadRequest()
                        .preloadIdx("contract-test")
                        .contentType("application/pdf")
                        .sha256(SHA256)
        );
    }

    public PaymentEventsRequestPagoPa paymentEventsRequestPagoPa() {

        return new PaymentEventsRequestPagoPa()
                .addEventsItem(
                        new PaymentEventPagoPa()
                                .noticeCode(NOTICE_CODE)
                                .creditorTaxId(CREDITOR_TAX_ID)
                                .paymentDate(OffsetDateTime.now().toString())
                                .amount(100)
                );
    }

    public PaymentEventsRequestF24 paymentEventsRequestF24() {

        return new PaymentEventsRequestF24()
                .addEventsItem(
                        new PaymentEventF24()
                                .iun("ABCD-EFGH-IJKL-202611-A-1")
                                .paymentDate("todo")
                                .recipientTaxId(RECIPIENT_TAX_ID)
                                .recipientType("PF")
                                .amount(100)
                );
    }
}