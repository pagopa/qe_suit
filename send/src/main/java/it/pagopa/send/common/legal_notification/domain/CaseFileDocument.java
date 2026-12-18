package it.pagopa.send.common.legal_notification.domain;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Documento scaricato dal fascicolo di una notifica: del contenuto tiene l'impronta, che basta a dire se due documenti
 * sono identici.
 */
public record CaseFileDocument(CaseFileDocumentType type, String sha256) {

    public static CaseFileDocument of(CaseFileDocumentType type, byte[] content) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(content);
            return new CaseFileDocument(type, HexFormat.of().formatHex(digest));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
