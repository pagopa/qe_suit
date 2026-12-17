package it.frontend.e2e.framework.web.adapter.model;

import it.frontend.e2e.framework.web.adapter.enums.Browser;

import java.util.List;

public record BrowserSettings(Browser browser, boolean headless, String downloadDirectory, List<String> arguments,
                              WebWaitSettings waits, boolean bidiEnabled) {
    public BrowserSettings {
        browser = browser == null ? Browser.CHROME : browser;
        downloadDirectory = downloadDirectory == null ? "target/downloads" : downloadDirectory;
        arguments = arguments == null ? List.of() : List.copyOf(arguments);
        waits = waits == null ? WebWaitSettings.defaults() : waits;
    }

    public BrowserSettings(Browser browser, boolean headless, String downloadDirectory, List<String> arguments,
                           WebWaitSettings waits) {
        this(browser, headless, downloadDirectory, arguments, waits, false);
    }

    public BrowserSettings(Browser browser, boolean headless, List<String> arguments, WebWaitSettings waits) {
        this(browser, headless, null, arguments, waits);
    }

    public BrowserSettings(Browser browser, boolean headless, List<String> arguments) {
        this(browser, headless, null, arguments, WebWaitSettings.defaults());
    }

    public BrowserSettings withBiDiEnabled(boolean enabled) {
        return new BrowserSettings(browser, headless, downloadDirectory, arguments, waits, enabled);
    }

    public static BrowserSettings defaults() {
        return new BrowserSettings(Browser.CHROME, false, List.of());
    }

    public static BrowserSettings of(String browserName, boolean headless, List<String> arguments) {
        return new BrowserSettings(Browser.from(browserName), headless, arguments);
    }

    public static BrowserSettings of(String browserName, boolean headless, String downloadDirectory, List<String> arguments, WebWaitSettings waits) {
        return new BrowserSettings(Browser.from(browserName), headless, downloadDirectory, arguments, waits);
    }
}
