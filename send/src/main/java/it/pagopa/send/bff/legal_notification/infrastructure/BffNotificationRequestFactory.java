package it.pagopa.send.bff.legal_notification.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.send.common.infrastructure.RandomNumericGenerator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationCommand;
import it.pagopa.send.common.legal_notification.domain.LegalNotificationCreationRequest;
import it.pagopa.send.common.legal_notification.domain.RecipientSpec;
import it.pagopa.send.common.legal_notification.infrastructure.factory.LegalNotificationRequestFactory;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.generated.openapi.clients.bff.model.NewNotificationRequestV26;
import it.pagopa.send.generated.openapi.clients.bff.model.NotificationStatusV26;
import it.pagopa.send.generated.openapi.clients.bff.model.PreLoadRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Richieste valide delle operazioni di {@code api-external-pn-bff-pa-notifications.yaml}, punto di partenza
 * dei contract test di fuzzing.
 * <p>
 * L'invio notifica riusa la pipeline di dominio ({@link LegalNotificationRequestFactory} +
 * {@link BffLegalNotificationMapper}) usata dal gateway BFF: il documento viene pre-caricato e il gruppo del
 * mittente risolto una sola volta per coppia mittente/destinatario, poi ogni richiesta e' una copia con
 * {@code paProtocolNumber} e {@code idempotenceToken} nuovi. L'unicita' e' sulla coppia: anche i casi che
 * mutano il numero di protocollo in un valore fisso (stringa vuota, blank) non vanno in conflitto (409)
 * con le notifiche dei run precedenti.
 */
@Component
@RequiredArgsConstructor
public class BffNotificationRequestFactory {

    private static final String PA_PROTOCOL_NUMBER_PREFIX = "9";
    private static final int PA_PROTOCOL_NUMBER_LENGTH = 13;
    private static final String IDEMPOTENCE_TOKEN_PREFIX = "contract-";
    private static final String TEST_PDF_CLASSPATH = "documents/test-attachment.pdf";
    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final int SEARCH_PAGE_SIZE = 10;
    private static final long SEARCH_WINDOW_DAYS = 30;

    private final LegalNotificationRequestFactory legalNotificationRequestFactory;
    private final BffLegalNotificationMapper mapper;
    private final CurrentUserSession currentUserSession;
    private final ObjectMapper objectMapper;

    private final Map<String, NewNotificationRequestV26> newNotificationTemplates = new HashMap<>();
    private String testPdfSha256;

    /**
     * Richiesta di invio notifica a valore legale, senza pagamenti, con un documento pre-caricato.
     * <p>
     * Alla prima chiamata per la coppia mittente/destinatario il documento viene pre-caricato con la sessione
     * del mittente: e' una sessione temporanea di setup, il contract test riapplica l'identita' di
     * {@code as(...)} prima della chiamata.
     */
    public NewNotificationRequestV26 newNotificationRequest(User sender, RecipientSpec recipient) {
        NewNotificationRequestV26 template = newNotificationTemplates.computeIfAbsent(
                sender.getUsername() + "->" + recipient.recipient().getUsername(),
                key -> newNotificationTemplate(sender, recipient));
        return objectMapper.convertValue(template, NewNotificationRequestV26.class)
                .paProtocolNumber(PA_PROTOCOL_NUMBER_PREFIX + RandomNumericGenerator.generate(PA_PROTOCOL_NUMBER_LENGTH))
                .idempotenceToken(IDEMPOTENCE_TOKEN_PREFIX + UUID.randomUUID());
    }

    /**
     * Preload di un documento PDF: un solo elemento (lo spec ne ammette da 1 a 15) con lo sha256 del PDF di test.
     */
    public PreLoadRequests preloadRequest() {
        PreLoadRequests requests = new PreLoadRequests();
        requests.add(new PreLoadRequest()
                .preloadIdx("doc-" + UUID.randomUUID())
                .contentType(PDF_CONTENT_TYPE)
                .sha256(testPdfSha256()));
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
     * Query di ricerca delle notifiche inviate: tutti i filtri dello spec con un valore valido, tranne
     * {@code nextPagesKey}, che richiede una chiave restituita da una ricerca precedente.
     * Lo stato e' un enum, cosi' che il fuzzing generi anche il valore fuori dominio.
     */
    public Map<String, Object> searchQueryParams(String iun, User recipient) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("startDate", now.minus(SEARCH_WINDOW_DAYS, ChronoUnit.DAYS).toString());
        query.put("endDate", now.plus(1, ChronoUnit.DAYS).toString());
        query.put("recipientId", recipient.getTaxId());
        query.put("status", NotificationStatusV26.ACCEPTED);
        query.put("iunMatch", iun);
        query.put("size", SEARCH_PAGE_SIZE);
        return query;
    }

    private NewNotificationRequestV26 newNotificationTemplate(User sender, RecipientSpec recipient) {
        currentUserSession.setUser(sender);
        LegalNotificationCreationRequest request = new LegalNotificationCreationRequest();
        legalNotificationRequestFactory.applyPreliminaryData(request, new LegalNotificationCreationCommand().sender(sender));
        legalNotificationRequestFactory.applyDocument(request);
        request.addRecipient(legalNotificationRequestFactory.resolveRecipient(recipient));
        legalNotificationRequestFactory.applySender(request, sender);
        return mapper.toBffRequest(request);
    }

    private String testPdfSha256() {
        if (testPdfSha256 == null) {
            try (InputStream is = new ClassPathResource(TEST_PDF_CLASSPATH).getInputStream()) {
                byte[] digest = MessageDigest.getInstance("SHA-256").digest(is.readAllBytes());
                testPdfSha256 = Base64.getEncoder().encodeToString(digest);
            } catch (IOException e) {
                throw new UncheckedIOException("Impossibile leggere il PDF di test: " + TEST_PDF_CLASSPATH, e);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
        return testPdfSha256;
    }
}
