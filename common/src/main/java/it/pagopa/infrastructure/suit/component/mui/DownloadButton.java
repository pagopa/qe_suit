package it.pagopa.infrastructure.suit.component.mui;

import it.pagopa.utils.async.PollingUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.Objects;

public interface DownloadButton extends Button {

    default void testDownload(String folder, Integer pollingMinutes) {
        testDownload(folder, pollingMinutes, () -> {});
    }

    /**
     * Waits for an asynchronously generated document, optionally refreshing its containing page
     * so that the button can reflect the latest backend state.
     */
    default void testDownload(String folder, Integer pollingMinutes, Runnable refreshPage) {
        clickWhenDownloadable(refreshPage, Duration.ofMinutes(pollingMinutes), Duration.ofSeconds(15));

        Path downloadDir = Paths.get(folder);
        PollingUtils.pollUntil(
                () -> {
                    try (var files = Files.list(downloadDir)) {
                        return files.anyMatch(path -> Files.isRegularFile(path)
                                && !path.toString().endsWith(".crdownload"));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                hasDownloadedFile -> hasDownloadedFile,
                Duration.ofMinutes(2),
                Duration.ofSeconds(15),
                "No file downloaded after 2 minutes");
    }

    default void clickWhenDownloadable(Runnable refreshPage, Duration timeout, Duration interval) {
        Objects.requireNonNull(refreshPage, "refreshPage");
        if (!isReadyForDownload()) {
            PollingUtils.pollUntil(
                    () -> {
                        if (isReadyForDownload()) {
                            return true;
                        }
                        refreshPage.run();
                        return isReadyForDownload();
                    },
                    ready -> ready,
                    timeout,
                    interval,
                    "Download button is not clickable after " + timeout.toSeconds() + " seconds");
        }
        click();
    }

    private boolean isReadyForDownload() {
        if (!exists(FindPolicy.CLICKABLE)) {
            return false;
        }
        try {
            return !isDisabled();
        } catch (NoSuchElementException e) {
            // The component may have been replaced between the clickability and state checks.
            return false;
        }
    }
}
