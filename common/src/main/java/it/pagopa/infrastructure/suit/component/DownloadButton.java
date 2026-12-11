package it.pagopa.infrastructure.suit.component;

import it.pagopa.utils.async.PollingUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

public interface DownloadButton extends Button {

    String WEB_PRODUCER_AGREEMENT_DETAILS_PAGE = "webProducerAgreementDetailsPage";
    String WEB_CONSUMER_AGREEMENT_DETAILS_PAGE = "webConsumerAgreementDetailsPage";
    String WEB_PRODUCER_PURPOSE_DETAILS_PAGE = "webProducerPurposeDetailsPage";
    String WEB_CONSUMER_PURPOSE_DETAILS_PAGE = "webConsumerPurposeDetailsPage";
    String WEB_PRODUCER_DELEGATION_DETAILS_PAGE = "webProducerDelegationDetailsPage";


    default void testDownload(String folder, Integer pollingMinutes) {
        PollingUtils.pollUntil(
                this::isDisabled,
                isDisabled -> !isDisabled,
                Duration.ofMinutes(pollingMinutes),
                Duration.ofSeconds(15),
                String.format("Button is still disabled after %s minutes", pollingMinutes));
        this.click();

        Path downloadDir = Paths.get("target/downloads/" + folder);
        PollingUtils.pollUntil(
                () -> {
                    try (var files = Files.list(downloadDir)) {
                        return files.anyMatch(path -> !path.toString().endsWith(".crdownload"));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                hasDownloadedFile -> hasDownloadedFile,
                Duration.ofMinutes(2),
                Duration.ofSeconds(15),
                "No file downloaded after 2 minutes");
    }
}
