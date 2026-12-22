package it.pagopa.send.common.legal_notification.domain;

import java.util.Arrays;

/**
 * Documenti del fascicolo probatorio di una notifica recapitata in digitale, con il nome che hanno nelle feature: l'atto,
 * l'avviso di avvenuta ricezione e le attestazioni opponibili a terzi.
 */
public enum CaseFileDocumentType {
    ATTACHMENT("atto notificato"),
    RECEIPT_NOTICE("avviso di avvenuta ricezione"),
    SENDER_ACK("attestazione di notifica presa in carico"),
    DIGITAL_DELIVERY("attestazione di notifica digitale"),
    RECIPIENT_ACCESS("attestazione di avvenuto accesso");

    private final String label;

    CaseFileDocumentType(String label) {
        this.label = label;
    }

    public static CaseFileDocumentType fromLabel(String label) {
        return Arrays.stream(values())
                .filter(type -> type.label.equals(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Documento del fascicolo non previsto: " + label));
    }
}
