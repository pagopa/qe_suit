package it.pagopa.send.deliverypa.infrastructure;

import it.pagopa.send.common.infrastructure.config.SendMapperConfig;
import it.pagopa.send.common.legal_notification.domain.DocumentRef;
import it.pagopa.send.common.legal_notification.domain.FeePolicy;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationRequest;
import it.pagopa.send.common.legal_notification.domain.NotificationDefaults;
import it.pagopa.send.common.legal_notification.domain.PagoPaIntMode;
import it.pagopa.send.common.legal_notification.domain.PhysicalCommunicationType;
import it.pagopa.send.common.legal_notification.domain.ResolvedF24Payment;
import it.pagopa.send.common.legal_notification.domain.ResolvedPagoPaPayment;
import it.pagopa.send.common.legal_notification.domain.ResolvedPayment;
import it.pagopa.send.common.legal_notification.domain.ResolvedRecipient;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.F24Payment;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NewNotificationRequestV26;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationAttachmentBodyRef;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationAttachmentDigests;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationDigitalAddress;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationDocument;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationFeePolicy;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationMetadataAttachment;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationPaymentAttachment;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationPaymentItem;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationPhysicalAddress;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.NotificationRecipientV24;
import it.pagopa.send.generated.openapi.clients.deliveryexternalpa.model.PagoPaPayment;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * Unico punto del canale B2B (API dirette, usate dalle PA, senza passare dal portale/BFF) che
 * conosce sia il dominio interno ({@link LegalNotificationCreationRequest}) sia il DTO OpenAPI del
 * client {@code deliveryexternalpa} — equivalente di {@code BffLegalNotificationMapper} per
 * quel canale. Oggi è usato solo dai contract test di questa API, ma la conversione resta qui
 * (non in {@code DeliveryExternalB2BPaRequestFactory}) perché è la stessa che servirà a un futuro
 * gateway di produzione per il canale B2B, quando verrà introdotto.
 */
@Mapper(config = SendMapperConfig.class)
public interface DeliveryExternalPaLegalNotificationMapper {

    default NewNotificationRequestV26 toB2BRequest(LegalNotificationCreationRequest source) {
        NewNotificationRequestV26 request = new NewNotificationRequestV26()
                .paProtocolNumber(source.getPaProtocolNumber())
                .subject(source.getSubject())
                ._abstract(source.getAbstractText())
                .addDocumentsItem(toDocument(source.getDocument()))
                .notificationFeePolicy(toB2BFeePolicy(source.getFeePolicy()))
                .physicalCommunicationType(toB2BPhysicalCommunicationType(source.getPhysicalCommunication()))
                .senderDenomination(source.getSenderDenomination())
                .senderTaxId(source.getSenderTaxId())
                .group(source.getGroup())
                .taxonomyCode(source.getTaxonomyCode())
                .paFee(source.getPaFee())
                .vat(source.getVat())
                .pagoPaIntMode(toB2BPagoPaIntMode(source.getPagoPaIntMode()))
                .physicalCommunicationPriority(source.getPhysicalCommunicationPriority())
                .additionalLanguages(source.getAdditionalLanguages())
                .cancelledIun(source.getCancelledIun())
                .amount(source.getAmount())
                .paymentExpirationDate(source.getPaymentExpirationDate());
        source.getRecipients().forEach(recipient -> request.addRecipientsItem(toRecipient(recipient)));
        return request;
    }

    NotificationFeePolicy toB2BFeePolicy(FeePolicy feePolicy);

    NewNotificationRequestV26.PhysicalCommunicationTypeEnum toB2BPhysicalCommunicationType(PhysicalCommunicationType type);

    NewNotificationRequestV26.PagoPaIntModeEnum toB2BPagoPaIntMode(PagoPaIntMode mode);

    default NotificationDocument toDocument(DocumentRef ref) {
        if (ref == null) {
            return null;
        }
        return new NotificationDocument()
                .digests(new NotificationAttachmentDigests().sha256(ref.sha256()))
                .contentType(ref.contentType())
                .ref(new NotificationAttachmentBodyRef().key(ref.key()).versionToken(ref.versionToken()));
    }

    default NotificationRecipientV24 toRecipient(ResolvedRecipient recipient) {
        List<NotificationPaymentItem> paymentItems = recipient.payments().stream()
                .map(this::toPaymentItem)
                .toList();
        return new NotificationRecipientV24()
                .recipientType(toRecipientType(recipient.type()))
                .taxId(recipient.taxId())
                .denomination(recipient.denomination())
                .physicalAddress(toPhysicalAddress(recipient.physicalAddress()))
                .digitalDomicile(toDigitalDomicile(recipient.digitalDomicile()))
                .payments(paymentItems.isEmpty() ? null : paymentItems);
    }

    /**
     * Un destinatario di notifica è per costruzione PF o PG, mai PA o PT.
     */
    default NotificationRecipientV24.RecipientTypeEnum toRecipientType(UserType type) {
        return switch (type) {
            case PF -> NotificationRecipientV24.RecipientTypeEnum.PF;
            case PG -> NotificationRecipientV24.RecipientTypeEnum.PG;
            case PA, PT -> throw new IllegalStateException(type + " non può essere destinatario di una notifica");
        };
    }

    default NotificationPhysicalAddress toPhysicalAddress(NotificationDefaults.PhysicalAddressDefaults address) {
        if (address == null) {
            return null;
        }
        return new NotificationPhysicalAddress()
                .at(address.at())
                .address(address.address())
                .addressDetails(address.addressDetails())
                .zip(address.zip())
                .municipality(address.municipality())
                .municipalityDetails(address.municipalityDetails())
                .province(address.province())
                .foreignState(address.foreignState());
    }

    default NotificationDigitalAddress toDigitalDomicile(String address) {
        if (address == null) {
            return null;
        }
        return new NotificationDigitalAddress().type(NotificationDigitalAddress.TypeEnum.PEC).address(address);
    }

    default NotificationPaymentItem toPaymentItem(ResolvedPayment payment) {
        if (payment instanceof ResolvedPagoPaPayment pagoPa) {
            return new NotificationPaymentItem().pagoPa(toPagoPaPayment(pagoPa));
        }
        if (payment instanceof ResolvedF24Payment f24) {
            return new NotificationPaymentItem().f24(toF24Payment(f24));
        }
        throw new IllegalArgumentException("Tipo di pagamento non gestito: " + payment.getClass());
    }

    default PagoPaPayment toPagoPaPayment(ResolvedPagoPaPayment payment) {
        return new PagoPaPayment()
                .noticeCode(payment.noticeCode())
                .creditorTaxId(payment.creditorTaxId())
                .applyCost(false)
                .attachment(toPaymentAttachment(payment.attachment()));
    }

    default F24Payment toF24Payment(ResolvedF24Payment payment) {
        return new F24Payment()
                .title(payment.title())
                .applyCost(false)
                .metadataAttachment(toMetadataAttachment(payment.attachment()));
    }

    default NotificationPaymentAttachment toPaymentAttachment(DocumentRef ref) {
        return new NotificationPaymentAttachment()
                .digests(new NotificationAttachmentDigests().sha256(ref.sha256()))
                .contentType(ref.contentType())
                .ref(new NotificationAttachmentBodyRef().key(ref.key()).versionToken(ref.versionToken()));
    }

    default NotificationMetadataAttachment toMetadataAttachment(DocumentRef ref) {
        return new NotificationMetadataAttachment()
                .digests(new NotificationAttachmentDigests().sha256(ref.sha256()))
                .contentType(ref.contentType())
                .ref(new NotificationAttachmentBodyRef().key(ref.key()).versionToken(ref.versionToken()));
    }
}
