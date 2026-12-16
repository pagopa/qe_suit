package it.pagopa.send.web.legal_notification.infrastructure;

import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.pagopa.send.common.kernel.domain.Channel;
import it.pagopa.send.common.legal_notification.application.DownloadRecipientAccessLegalFactGateway;
import it.pagopa.send.common.legal_notification.infrastructure.StoredFilePrefix;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Scarica l'attestazione di avvenuto accesso dalla pagina "Stato della notifica" del portale del destinatario. La pagina
 * la elenca solo se al caricamento l'accesso era già registrato, quindi la si riapre finché l'attestazione compare.
 */
@Service
@RequiredArgsConstructor
public class WebDownloadRecipientAccessLegalFactGateway implements DownloadRecipientAccessLegalFactGateway {

    private static final Duration LEGAL_FACT_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration LEGAL_FACT_INTERVAL = Duration.ofSeconds(5);

    private final WebReceivedNotificationNavigator navigator;
    private final WebPdfDownloader pdfDownloader;

    @Override
    public String downloadRecipientAccessLegalFact(String iun) {
        PollingUtils.pollUntil(
                () -> isLegalFactInTimeline(iun),
                Boolean::booleanValue,
                LEGAL_FACT_TIMEOUT,
                LEGAL_FACT_INTERVAL,
                "La cronologia della notifica " + iun + " non mostra l'attestazione di avvenuto accesso");
        navigator.recipientAccessLegalFact().click();
        return pdfDownloader.downloadPdfFromCurrentUrl(StoredFilePrefix.LEGAL_FACT.getValue());
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.WEB_BROWSER;
    }

    private boolean isLegalFactInTimeline(String iun) {
        navigator.openTimeline(iun);
        return navigator.recipientAccessLegalFact().exists(FindPolicy.PRESENT);
    }
}
