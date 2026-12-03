package it.pagopa.infrastructure.suit.component;

import it.pagopa.utils.async.PollingUtils;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public interface DownloadButton extends Button {

    default void testDownload(Integer pollingMinutes) {
        PollingUtils.pollUntil(
                this::isDisabled,
                isDisabled -> !isDisabled,
                Duration.ofMinutes(pollingMinutes),
                Duration.ofSeconds(15),
                String.format("Button is still disabled after %s minutes", pollingMinutes));
        this.click();
    }
}
