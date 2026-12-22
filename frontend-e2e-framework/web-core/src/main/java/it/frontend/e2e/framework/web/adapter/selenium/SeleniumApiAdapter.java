package it.frontend.e2e.framework.web.adapter.selenium;

import it.frontend.e2e.framework.core.assertion.AssertionAction;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.model.WebWaitSettings;
import it.frontend.e2e.framework.web.adapter.selenium.operations.BrowserOperations;
import it.frontend.e2e.framework.web.adapter.selenium.operations.BrowserOperationsFactory;
import it.frontend.e2e.framework.web.capability.core.Gettable;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.frontend.e2e.framework.web.model.location.Url;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.bidi.HasBiDi;
import org.openqa.selenium.bidi.browsingcontext.BrowsingContext;
import org.openqa.selenium.bidi.module.Script;
import org.openqa.selenium.bidi.script.EvaluateResultSuccess;
import org.openqa.selenium.devtools.NetworkInterceptor;
import org.openqa.selenium.remote.http.Filter;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;
import java.util.function.Supplier;

@Slf4j
public final class SeleniumApiAdapter implements IWebPresentationApiAdapter {

    private final long retryWaitTimeoutSeconds;
    private final long defaultWaitTimeoutSeconds;
    private final long existsTimeoutSeconds;
    private final WebDriver driver;
    private final BrowserOperations operations;
    private boolean contextReset;

    public SeleniumApiAdapter(BrowserSettings settings) {
        this(settings, null);
    }

    public SeleniumApiAdapter(BrowserSettings settings, MockConfiguration mockConfiguration) {
        BrowserSettings safeSettings =
                settings == null ? BrowserSettings.defaults() : settings;
        safeSettings = BrowserOperationsFactory.configure(safeSettings, mockConfiguration);

        this.driver = WebDriverFactory.create(safeSettings.browser(), safeSettings);
        try {
            this.operations = BrowserOperationsFactory.create(driver, mockConfiguration);
        } catch (RuntimeException | Error failure) {
            try {
                driver.quit();
            } catch (RuntimeException | Error cleanup) {
                if (failure != cleanup) failure.addSuppressed(cleanup);
            }
            throw failure;
        }

        // Log per identificare ogni sessione Chrome creata
        log.info("Chrome WebDriver created: {}", driver);

        this.defaultWaitTimeoutSeconds = safeSettings.waits().defaultWaitTimeoutSeconds();
        this.retryWaitTimeoutSeconds = safeSettings.waits().retryWaitTimeoutSeconds();
        this.existsTimeoutSeconds = safeSettings.waits().existsTimeoutSeconds();
    }


    SeleniumApiAdapter(WebDriver driver, long defaultWaitTimeoutSeconds) {
        if (driver == null) {
            throw new IllegalArgumentException("driver cannot be null");
        }
        this.driver = driver;
        this.operations = BrowserOperationsFactory.create(driver, null);
        this.defaultWaitTimeoutSeconds = defaultWaitTimeoutSeconds;
        this.retryWaitTimeoutSeconds = 60;
        this.existsTimeoutSeconds = 0;
    }

    SeleniumApiAdapter(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("driver cannot be null");
        }
        this.driver = driver;
        this.operations = BrowserOperationsFactory.create(driver, null);
        WebWaitSettings defaults = WebWaitSettings.defaults();
        this.defaultWaitTimeoutSeconds = defaults.defaultWaitTimeoutSeconds();
        this.retryWaitTimeoutSeconds = defaults.retryWaitTimeoutSeconds();
        this.existsTimeoutSeconds = defaults.existsTimeoutSeconds();
    }

    SeleniumApiAdapter(WebDriver driver, WebWaitSettings waits) {
        this.driver = java.util.Objects.requireNonNull(driver, "driver");
        this.operations = BrowserOperationsFactory.create(driver, null);
        WebWaitSettings settings = java.util.Objects.requireNonNull(waits, "waits");
        this.defaultWaitTimeoutSeconds = settings.defaultWaitTimeoutSeconds();
        this.retryWaitTimeoutSeconds = settings.retryWaitTimeoutSeconds();
        this.existsTimeoutSeconds = settings.existsTimeoutSeconds();
    }

    public AutoCloseable interceptNetwork(Filter filter) {
        return new NetworkInterceptor(driver, filter);
    }

    @Override
    public Optional<WebPresentationElement> findElement(XPathSelector selector) {
        return findElement(selector, Gettable.FindPolicy.CLICKABLE);
    }

    @Override
    public Optional<WebPresentationElement> findElement(XPathSelector selector, Gettable.FindPolicy findPolicy) {
        try {
            WebPresentationElement webPresentationElement = withRetry(() -> {
                WebElement webElement = findWebElement(selector, defaultWaitTimeoutSeconds, findPolicy);
                return toPresentationElement(selector, webElement);
            });
            return Optional.of(webPresentationElement);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean exists(XPathSelector selector, Gettable.FindPolicy policy) {
        By by = toBy(selector);
        try {
            if (existsTimeoutSeconds > 0) {
                findWebElement(selector, existsTimeoutSeconds, policy);
                return true;
            }
            // No explicit wait and no outer retry: a snapshot of the current DOM.
            // Requires WebDriver implicit wait = 0 for an immediate lookup.
            return driver.findElements(by).stream().anyMatch(element -> {
                try {
                    return switch (policy) {
                        case PRESENT -> true;
                        case VISIBLE -> element.isDisplayed();
                        case CLICKABLE -> element.isDisplayed() && element.isEnabled();
                    };
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            });
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    @Override
    public Optional<WebPresentationElement> findElementAndAssert(XPathSelector selector, AssertionAction<WebPresentationElement> assertion) {
        Optional<WebPresentationElement> element = findElement(selector);
        element.ifPresent(found -> applyAssertion(found, assertion));
        return element;
    }

    @Override
    public Optional<List<WebPresentationElement>> findElements(XPathSelector selector) {
        return findElements(selector, Gettable.FindPolicy.CLICKABLE);
    }

    @Override
    public Optional<List<WebPresentationElement>> findElements(XPathSelector selector, Gettable.FindPolicy policy) {
        try {
            List<WebPresentationElement> elements = withRetry(() -> {
                List<WebElement> webElements = findWebElements(selector, policy);

                return webElements.stream()
                        .map(webElement -> toPresentationElement(selector, webElement))
                        .toList();
            });

            return Optional.of(elements);
        } catch (Exception e) {
            log.warn(
                    "Unable to resolve collection. Selector: {} | Policy: {}",
                    selector,
                    policy,
                    e
            );
            return Optional.empty();
        }
    }

    @Override
    public Optional<List<WebPresentationElement>> findElementsAndAssert(XPathSelector selector, AssertionAction<WebPresentationElement> assertion) {
        Optional<List<WebPresentationElement>> elements = findElements(selector);
        elements.ifPresent(foundElements -> foundElements.forEach(found -> applyAssertion(found, assertion)));
        return elements;
    }

    @Override
    public void click(XPathSelector selector) {
        withRetry(() -> {
            WebElement element = findWebElement(selector, defaultWaitTimeoutSeconds, Gettable.FindPolicy.CLICKABLE);
            operations.click(element);
            return element;
        });
    }

    @Override
    public List<String> clickAndGetRequestUrls(XPathSelector selector) {
        if (selector == null) {
            throw new IllegalArgumentException("selector cannot be null");
        }
        if (!(driver instanceof JavascriptExecutor js)) {
            throw new IllegalStateException("Driver does not support JavascriptExecutor");
        }
        String observationKey = "__suitRequests_" + UUID.randomUUID();
        RuntimeException failure = null;
        WebElement element = findWebElement(selector, defaultWaitTimeoutSeconds, Gettable.FindPolicy.CLICKABLE);
        try {
            js.executeScript("""
                    if (typeof PerformanceObserver !== 'function' ||
                        !PerformanceObserver.supportedEntryTypes.includes('resource')) {
                        throw new Error('Resource timing observation is not supported');
                    }
                    const start = performance.now();
                    const state = { urls: [], lastEntry: start };
                    state.observer = new PerformanceObserver(list => {
                        for (const entry of list.getEntries()) {
                            if (entry.startTime >= start &&
                                (entry.initiatorType === 'fetch' ||
                                 entry.initiatorType === 'xmlhttprequest') &&
                                /^https?:/.test(entry.name)) {
                                state.urls.push(entry.name);
                                state.lastEntry = performance.now();
                            }
                        }
                    });
                    window[arguments[0]] = state;
                    state.observer.observe({ type: 'resource' });
                    """, observationKey);
            operations.click(element);
            return new WebDriverWait(driver, Duration.ofSeconds(defaultWaitTimeoutSeconds))
                    .withMessage("No HTTP API request observed or collection did not become quiet within "
                            + defaultWaitTimeoutSeconds + " seconds after click: " + selector)
                    .until(ignored -> {
                        Object result = js.executeScript("""
                                const state = window[arguments[0]];
                                if (!state) {
                                    throw new Error('Request observation lost: full-page navigation is unsupported');
                                }
                                return state.urls.length > 0 &&
                                    performance.now() - state.lastEntry >= 1000 ? state.urls : null;
                                """, observationKey);
                        if (result == null) {
                            return null;
                        }
                        if (!(result instanceof List<?> values) ||
                                values.isEmpty() || values.stream().anyMatch(value -> !(value instanceof String))) {
                            throw new IllegalStateException("Invalid request URL collection returned by browser");
                        }
                        return values.stream().map(String.class::cast).toList();
                    });
        } catch (RuntimeException e) {
            failure = e;
            throw e;
        } finally {
            try {
                js.executeScript("""
                        const state = window[arguments[0]];
                        if (state) {
                            state.observer.disconnect();
                            delete window[arguments[0]];
                        }
                        """, observationKey);
            } catch (RuntimeException cleanupFailure) {
                if (failure != null) {
                    failure.addSuppressed(cleanupFailure);
                } else {
                    throw cleanupFailure;
                }
            }
        }
    }

    @Override
    public void clickAndAssert(XPathSelector selector, AssertionAction<WebPresentationElement> assertion) {
        click(selector);
        findElement(selector, Gettable.FindPolicy.CLICKABLE).ifPresent(found -> applyAssertion(found, assertion));
    }

    @Override
    public void sendText(XPathSelector selector, String text) {
        withRetry(() -> {
            WebElement element = findWebElement(selector, Gettable.FindPolicy.CLICKABLE);
            element.sendKeys(text);
            return element;
        });
    }

    @Override
    public void sendTextAndAssert(XPathSelector selector, String text, AssertionAction<WebPresentationElement> assertion) {
        sendText(selector, text);
        findElement(selector, Gettable.FindPolicy.CLICKABLE).ifPresent(found -> applyAssertion(found, assertion));
    }

    @Override
    public void sendFile(XPathSelector selector, String absolutePath) {
        // file inputs: presenceOfElementLocated, no scroll, no focus, just sendKeys.
        // è necessario l'uso esplicito di presenceOfElementLocated pertanto il metodo centralizzato findWebElement non è adatto
        WebElement element = new WebDriverWait(driver, Duration.ofSeconds(defaultWaitTimeoutSeconds))
                .until(ExpectedConditions.presenceOfElementLocated(toBy(selector)));
        element.sendKeys(absolutePath);
    }

    @Override
    public void clear(XPathSelector selector) {
        withRetry(() -> {
            WebElement element = findWebElement(selector, Gettable.FindPolicy.CLICKABLE);

            // 1. Gestione Cross-Platform: Rileva se gira su Mac (COMMAND) o Windows/Linux (CONTROL)
            boolean isMac = System.getProperty("os.name").toLowerCase().contains("mac");
            org.openqa.selenium.Keys modifier = isMac ? org.openqa.selenium.Keys.COMMAND : org.openqa.selenium.Keys.CONTROL;

            // 2. STRATEGIA A: Tenta il "Seleziona tutto e Cancella" nativo
            operations.perform(new org.openqa.selenium.interactions.Actions(driver)
                    .click(element)
                    .keyDown(modifier)
                    .sendKeys("a")
                    .keyUp(modifier)
                    .sendKeys(org.openqa.selenium.Keys.BACK_SPACE));

            // 3. STRATEGIA B (Fallback di robustezza): Se il Ctrl+A/Cmd+A è stato ignorato dal browser
            // (tipico di Material-UI e dei campi type="number"), eliminiamo il valore a ritroso.
            String currentValue = element.getAttribute("value");
            if (currentValue != null && !currentValue.isEmpty()) {
                // Mandiamo il cursore alla fine del testo per sicurezza
                element.sendKeys(org.openqa.selenium.Keys.END);

                // Premiamo BACK_SPACE tante volte quanti sono i caratteri rimasti.
                // Questo costringe lo Stato di React ad accorgersi dell'evento di input!
                int length = currentValue.length();
                for (int i = 0; i < length; i++) {
                    element.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
                }
            }

            return element;
        });
    }

    @Override
    public void clearAndAssert(XPathSelector selector, AssertionAction<WebPresentationElement> assertion) {
        clear(selector);
        findElement(selector, Gettable.FindPolicy.CLICKABLE).ifPresent(found -> applyAssertion(found, assertion));
    }

    @Override
    public boolean isDisplayed(XPathSelector selector) {
        try {
            return findWebElement(selector, Gettable.FindPolicy.VISIBLE).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean isEnabled(XPathSelector selector) {
        try {
            return findWebElement(selector, Gettable.FindPolicy.PRESENT).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Optional<String> getText(XPathSelector selector) {
        try {
            String text = withRetry(() -> {
                WebElement element = findWebElement(selector, Gettable.FindPolicy.VISIBLE);
                return resolveElementText(element);
            });
            return Optional.of(text);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getTextAndAssert(XPathSelector selector, AssertionAction<String> assertion) {
        Optional<String> text = getText(selector);
        text.ifPresent(found -> applyAssertion(found, assertion));
        return text;
    }

    @Override
    public void waitForElement(XPathSelector selector, long timeoutSeconds) {
        findWebElement(selector, timeoutSeconds, Gettable.FindPolicy.PRESENT);
    }

    @Override
    public void waitUntilElementDisappears(XPathSelector selector, long timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.invisibilityOfElementLocated(toBy(selector)));
    }

    @Override
    public Url getLocation() {
        return Url.of(operations.getCurrentUrl());
    }

    @Override
    public Url getLocationAndAssert(AssertionAction<Url> assertion) {
        Url location = getLocation();
        applyAssertion(location, assertion);
        return location;
    }

    @Override
    public void navigateTo(Url locator) {
        operations.navigateTo(locator.getUrl());
    }

    @Override
    public void refresh() {
        operations.refresh();
    }

    @Override
    public String documentIdentity() {
        if (!(driver instanceof JavascriptExecutor js)) {
            throw new IllegalStateException("Document identity requires JavascriptExecutor");
        }
        return String.valueOf(js.executeScript("return performance.timeOrigin;"));
    }

    @Override
    public long mockRequestCount(String ruleId) {
        return operations.mockRequestCount(ruleId);
    }

    @Override
    public Duration withPageInBackground(Runnable observation) {
        java.util.Objects.requireNonNull(observation, "Background observation is required");
        if (!(driver instanceof JavascriptExecutor js)) {
            throw new IllegalStateException("Page visibility observation requires JavascriptExecutor");
        }
        String original = driver.getWindowHandle();
        String key = "__suitVisibility_" + UUID.randomUUID();
        js.executeScript("""
                if (document.visibilityState !== 'visible') throw new Error('Page is not initially visible');
                const state = { hiddenAt: null, visibleAt: null, transitions: [] };
                state.listener = () => {
                    if (state.transitions.length < 32) {
                        state.transitions.push({ state: document.visibilityState, at: Date.now() });
                    }
                    if (document.visibilityState === 'hidden' && state.hiddenAt === null) {
                        state.hiddenAt = performance.now();
                    } else if (document.visibilityState === 'visible' && state.hiddenAt !== null
                            && state.visibleAt === null) {
                        state.visibleAt = performance.now();
                    }
                };
                window[arguments[0]] = state;
                document.addEventListener('visibilitychange', state.listener);
                """, key);
        String background = null;
        Throwable primary = null;
        Duration hiddenFor = Duration.ZERO;
        try {
            // A real second tab changes visibility without changing the app or reloading it.
            // The observation callback must use session-level state, not the DOM of the hidden tab.
            driver.switchTo().newWindow(WindowType.TAB);
            background = driver.getWindowHandle();
            if (original.equals(background)) throw new IllegalStateException("A separate browser tab is required");
            if (driver instanceof HasBiDi bidi && bidi.maybeGetBiDi().isPresent()) {
                // Switching the WebDriver handle alone need not activate the new tab.
                new BrowsingContext(driver, background).activate();
                // Inspect the original context without switching back or changing visibility.
                try (Script script = new Script(original, driver)) {
                    new WebDriverWait(driver, Duration.ofSeconds(defaultWaitTimeoutSeconds))
                            .withMessage("Polling setup failed: original page did not become hidden")
                            .until(ignored -> isContinuouslyHidden(script, original, key));
                    log.info("[POLLING VISIBILITY] observation started with original context hidden");
                    observation.run();
                    if (!isContinuouslyHidden(script, original, key)) {
                        throw new AssertionError("Polling setup failed: original page became visible during observation");
                    }
                }
            } else {
                observation.run();
            }
        } catch (RuntimeException | Error failure) {
            primary = failure;
            throw failure;
        } finally {
            try {
                if (background != null && !original.equals(background)
                        && driver.getWindowHandles().contains(background)) {
                    driver.switchTo().window(background);
                    driver.close();
                }
                driver.switchTo().window(original);
                try {
                    Object visibility = js.executeScript("""
                            const state = window[arguments[0]];
                            return state ? { transitions: state.transitions, current: document.visibilityState,
                                hiddenAt: state.hiddenAt, visibleAt: state.visibleAt } : { documentReplaced: true };
                            """, key);
                    log.info("[POLLING VISIBILITY] context={} history={}", original, visibility);
                } catch (RuntimeException diagnosticFailure) {
                    log.debug("Visibility diagnostics unavailable ({})", diagnosticFailure.getClass().getSimpleName());
                }
                if (primary == null) {
                    hiddenFor = new WebDriverWait(driver, Duration.ofSeconds(defaultWaitTimeoutSeconds))
                            .withMessage("Original page did not transition from hidden to visible")
                            .until(ignored -> {
                                Object elapsed = js.executeScript("""
                                        const state = window[arguments[0]];
                                        if (!state) throw new Error('Document was replaced during visibility observation');
                                        if (state.hiddenAt === null || state.visibleAt === null
                                                || document.visibilityState !== 'visible') return null;
                                        return state.visibleAt - state.hiddenAt;
                                        """, key);
                                return elapsed instanceof Number millis
                                        ? Duration.ofMillis(millis.longValue()) : null;
                            });
                }
                js.executeScript("""
                        const state = window[arguments[0]];
                        if (state) {
                            document.removeEventListener('visibilitychange', state.listener);
                            delete window[arguments[0]];
                        }
                        """, key);
            } catch (RuntimeException | Error cleanup) {
                if (primary == null) throw cleanup;
                if (primary != cleanup) primary.addSuppressed(cleanup);
            }
        }
        return hiddenFor;
    }

    private static boolean isContinuouslyHidden(Script script, String context, String key) {
        // key is generated locally from a UUID, never from application/user input.
        String expression = "(() => { const state = window['" + key + "']; "
                + "return !!state && state.hiddenAt !== null && state.visibleAt === null "
                + "&& document.visibilityState === 'hidden'; })()";
        var result = script.evaluateFunctionInBrowsingContext(context, expression, false, Optional.empty());
        return result instanceof EvaluateResultSuccess success
                && Boolean.TRUE.equals(success.getResult().getValue().orElse(null));
    }

    @Override
    public void navigateToAndAssert(Url locator, AssertionAction<Url> assertion) {
        navigateTo(locator);
        Url current = getLocation();
        applyAssertion(current, assertion);
    }

    @Override
    public Optional<String> getCookieValue(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }

        try {
            org.openqa.selenium.Cookie cookie = driver.manage().getCookieNamed(name);
            return Optional.ofNullable(cookie)
                    .map(org.openqa.selenium.Cookie::getValue)
                    .filter(value -> !value.isBlank());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void setCookie(String domain, String name, String value) {
        if (domain == null || domain.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("domain and name cannot be null or blank");
        }

        // via CDP: WebDriver's addCookie only writes cookies for the domain of the page currently open
        if (!(driver instanceof org.openqa.selenium.chromium.HasCdp cdp)) {
            throw new IllegalStateException("Driver does not support the Chrome DevTools Protocol");
        }

        try {
            cdp.executeCdpCommand("Network.setCookie", Map.of(
                    "name", name,
                    "value", value,
                    // the leading dot makes it a domain cookie: a plain host would give a host-only cookie
                    "domain", domain.startsWith(".") ? domain : "." + domain,
                    "path", "/",
                    "secure", true
            ));
        } catch (Exception e) {
            throw new RuntimeException("Unable to set cookie: " + name + " for domain: " + domain, e);
        }
    }

    @Override
    public byte[] takeScreenshot() {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            throw new RuntimeException("Unable to take screenshot", e);
        }
    }

    @Override
    public Optional<String> getLocalStorageItem(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }

        if (!(driver instanceof JavascriptExecutor js)) {
            return Optional.empty();
        }

        try {
            Object value = js.executeScript(
                    "return window.localStorage.getItem(arguments[0]);",
                    key
            );
            return Optional.ofNullable((String) value)
                    .filter(v -> !v.isBlank());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getSessionStorageItem(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }

        if (!(driver instanceof JavascriptExecutor js)) {
            return Optional.empty();
        }

        try {
            Object value = js.executeScript(
                    "return window.sessionStorage.getItem(arguments[0]);",
                    key
            );
            return Optional.ofNullable((String) value)
                    .filter(v -> !v.isBlank());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void setLocalStorageItem(String key, String value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key cannot be null or blank");
        }

        if (!(driver instanceof JavascriptExecutor js)) {
            throw new IllegalStateException("Driver does not support JavascriptExecutor");
        }

        try {
            js.executeScript(
                    "window.localStorage.setItem(arguments[0], arguments[1]);",
                    key,
                    value
            );
        } catch (Exception e) {
            throw new RuntimeException("Unable to set localStorage item for key: " + key, e);
        }
    }

    @Override
    public void setSessionStorageItem(String key, String value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key cannot be null or blank");
        }

        if (!(driver instanceof JavascriptExecutor js)) {
            throw new IllegalStateException("Driver does not support JavascriptExecutor");
        }

        try {
            js.executeScript(
                    "window.sessionStorage.setItem(arguments[0], arguments[1]);",
                    key,
                    value
            );
        } catch (Exception e) {
            throw new RuntimeException("Unable to set sessionStorage item for key: " + key, e);
        }
    }

    private void logBrowserDiagnostics() {
        if (!(driver instanceof org.openqa.selenium.chrome.ChromeDriver)) return;
        try {
            Map<String, Long> categories = new java.util.TreeMap<>();
            for (var entry : driver.manage().logs().get("browser")) {
                if (entry.getLevel().intValue() < java.util.logging.Level.WARNING.intValue()) continue;
                String message = entry.getMessage();
                String category = "other";
                for (String known : List.of("Invalid time value", "TypeError", "ReferenceError", "SyntaxError", "RangeError",
                        "ChunkLoadError", "ZodError", "AxiosError", "ERR_FAILED", "ERR_BLOCKED_BY_CLIENT",
                        "Failed to load resource", "Cannot read properties of undefined", "Cannot read properties of null")) {
                    if (message.contains(known)) {
                        category = known;
                        break;
                    }
                }
                categories.merge(category, 1L, Long::sum);
            }
            if (!categories.isEmpty()) log.info("[BROWSER CONSOLE] warning/error categories={}", categories);
            if (driver instanceof JavascriptExecutor js) {
                Object page = js.executeScript("""
                        const title = document.querySelector('h1')?.textContent?.trim() || '';
                        return { ready: document.readyState, hasTitle: !!title,
                            catalogTitle: title === 'Catalogo degli e-service',
                            errorTitle: title === 'Errore inaspettato',
                            keywordLabel: !!document.querySelector('label[for=keyword]'),
                            allServicesTab: [...document.querySelectorAll('[role=tab]')].some(tab =>
                                tab.getAttribute('aria-selected') === 'true' && tab.textContent.trim() === 'Tutti gli e-service') };
                        """);
                log.info("[BROWSER PAGE] {}", page);
            }
        } catch (RuntimeException diagnosticFailure) {
            log.debug("Browser diagnostics unavailable ({})", diagnosticFailure.getClass().getSimpleName());
        }
    }

    @Override
    public synchronized void close() {
        try {
            if (!contextReset) logBrowserDiagnostics();
            log.info("Closing Chrome WebDriver: {}", driver);
            operations.close();
            log.info("Chrome WebDriver closed: {}", driver);
        } finally {
            // Repeated verification must not reset a subsequently opened suite context.
            if (!contextReset) {
                contextReset = true;
                WebSuiteContext.reset();
            }
        }
    }

    private WebElement findWebElement(XPathSelector selector, long timeoutSeconds, Gettable.FindPolicy policy) {

        By by = toBy(selector);
        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(timeoutSeconds)
        );

        return switch (policy) {
            case CLICKABLE -> wait.until(ExpectedConditions.elementToBeClickable(by));

            case VISIBLE -> wait.until(ExpectedConditions.visibilityOfElementLocated(by));

            case PRESENT -> wait.until(ExpectedConditions.presenceOfElementLocated(by));
        };
    }

    private WebElement findWebElement(XPathSelector selector, Gettable.FindPolicy policy) {
        return findWebElement(selector, defaultWaitTimeoutSeconds, policy);
    }

    private List<WebElement> findWebElements(XPathSelector selector, long timeoutSeconds, Gettable.FindPolicy policy) {

        By by = toBy(selector);
        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(timeoutSeconds)
        );

        return switch (policy) {
            case VISIBLE -> wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by));

            case PRESENT -> wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(by));

            case CLICKABLE -> wait.until(driver -> {
                List<WebElement> elements =
                        ExpectedConditions.presenceOfAllElementsLocatedBy(by)
                                .apply(driver);

                if (elements == null || elements.isEmpty()) {
                    return null;
                }

                return elements.stream().allMatch(WebElement::isEnabled)
                        ? elements
                        : null;
            });
        };
    }

    private List<WebElement> findWebElements(XPathSelector selector, Gettable.FindPolicy policy) {
        return findWebElements(selector, defaultWaitTimeoutSeconds, policy);
    }

    private By toBy(XPathSelector selector) {
        return new By.ByXPath(selector.getSelector());
    }

    private WebPresentationElement toPresentationElement(XPathSelector selector, WebElement webElement) {
        WebPresentationElement element = new WebPresentationElement(selector, getLocation());
        element.setText(resolveElementText(webElement));
        element.setTag(webElement.getTagName());
        element.setAttributes(readAttributes(webElement));
        return element;
    }

    @Override
    public String getAccessibleName(XPathSelector selector) {
        try {
            String name = withRetry(() -> findWebElement(selector, Gettable.FindPolicy.PRESENT)
                    .getAccessibleName());
            if (name == null) {
                throw new IllegalStateException("WebDriver returned a null accessible name");
            }
            return name;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to read accessible name for " + selector, exception);
        }
    }

    private String resolveElementText(WebElement element) {
        String tagName = element.getTagName();
        if (tagName != null) {
            String normalizedTag = tagName.toLowerCase();
            if ("input".equals(normalizedTag) || "textarea".equals(normalizedTag)) {
                String value = element.getAttribute("value");
                return value == null ? "" : value;
            }
        }

        String text = element.getText();
        return text == null ? "" : text;
    }

    private <T> void applyAssertion(T value, AssertionAction<T> assertion) {
        if (assertion != null) {
            assertion.assertOn(value);
        }
    }

    private Map<String, String> readAttributes(WebElement element) {
        if (!(driver instanceof JavascriptExecutor js)) {
            return Map.of();
        }

        Object raw = js.executeScript(
                "const attrs = arguments[0].attributes;" +
                        "const out = {};" +
                        "for (let i =0; i < attrs.length; i++) {" +
                        " out[attrs[i].name] = attrs[i].value;" +
                        "}" +
                        "return out;",
                element);
        if (raw instanceof Map<?, ?> map) {
            Map<String, String> attributes = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                attributes.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
            }
            return attributes;
        }

        return Map.of();
    }

    private <T> T withRetry(Supplier<T> action) {
        long end = System.currentTimeMillis() + (retryWaitTimeoutSeconds * 1000);
        Throwable lastException = null;
        log.info("Starting action with retry mechanism. Will retry for up to {} seconds if exception occurs.", retryWaitTimeoutSeconds);
        while (System.currentTimeMillis() < end) {
            log.info("Attempting action. Time remaining for retries: {} seconds", (end - System.currentTimeMillis()) / 1000);

            try {
                return action.get();
            } catch (StaleElementReferenceException | ElementNotInteractableException | TimeoutException e) {
                lastException = e;
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted during retry", ie);
                }
            }
        }
        log.info("Action failed after retries. No more attempts will be made.");
        throw new RuntimeException("Action failed after retries", lastException);
    }
}
