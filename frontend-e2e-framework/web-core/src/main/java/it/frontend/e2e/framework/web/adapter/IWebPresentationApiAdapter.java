package it.frontend.e2e.framework.web.adapter;

import it.frontend.e2e.framework.core.adapter.IPresentationApiAdapter;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.model.WebPresentationElement;
import it.frontend.e2e.framework.web.model.location.Url;

import java.util.List;
import java.util.Optional;

public interface IWebPresentationApiAdapter
        extends IPresentationApiAdapter<XPathSelector, Url, WebPresentationElement> {

    /** Returns the computed name; lookup/driver failures are propagated, not treated as absence. */
    String getAccessibleName(XPathSelector selector);

    /**
     * Clicks once and observes newly completed HTTP API resource URLs.
     * Existing adapters need not support this optional operation.
     */
    default List<String> clickAndGetRequestUrls(XPathSelector selector) {
        throw new UnsupportedOperationException("Request URL capture is not supported by this adapter");
    }

    Optional<String> getCookieValue(String name);

    /**
     * Writes a cookie for the given domain, with path "/", without needing a page of that domain to be open: it can be
     * written before the first navigation, so the page finds it on its first load. The cookie is a domain cookie, as
     * a page script would write it: some scripts (e.g. cookie consent banners) drop host-only cookies with their name.
     */
    void setCookie(String domain, String name, String value);

    /** Takes a PNG screenshot of the visible area of the current page, e.g. to see the page when a test fails. */
    byte[] takeScreenshot();

    Optional<WebPresentationElement> findElement(XPathSelector selector, Gettable.FindPolicy findPolicy);

    boolean exists(XPathSelector selector, Gettable.FindPolicy policy);

    Optional<List<WebPresentationElement>> findElements(XPathSelector selector, Gettable.FindPolicy policy);
    Optional<String> getLocalStorageItem(String key);
    Optional<String> getSessionStorageItem(String key);
    void setLocalStorageItem(String key, String value);
    void setSessionStorageItem(String key, String value);
    default void refresh() {}

    default String documentIdentity() {
        throw new UnsupportedOperationException("Document identity observation is not supported by this adapter");
    }

    default long mockRequestCount(String ruleId) {
        throw new UnsupportedOperationException("Mock request observation is not supported by this adapter");
    }

    default java.time.Duration withPageInBackground(Runnable observation) {
        throw new UnsupportedOperationException("Background page observation is not supported by this adapter");
    }
}