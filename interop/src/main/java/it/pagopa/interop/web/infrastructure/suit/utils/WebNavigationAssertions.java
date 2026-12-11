package it.pagopa.interop.web.infrastructure.suit.utils;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.core.model.selector.XPathSelector;
import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteContext;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;

public final class WebNavigationAssertions {

    private static final String BREADCRUMBS_SELECTOR = "//nav[contains(@class, 'MuiBreadcrumbs-root')]";

    private WebNavigationAssertions() {
    }

    public static void isActionLinkAbsent(String text) {
        Assertions.assertThat(isPresent("//a[normalize-space()='" + text + "']"))
                .as("Action Link '" + text + "' should not be present")
                .isFalse();
    }

    public static void isActionLinkAbsent(String text, SoftAssertions softly) {
        softly.assertThat(isPresent("//a[normalize-space()='" + text + "']"))
                .as("Action Link '" + text + "' should not be present")
                .isFalse();
    }

    public static void isBreadcrumbsAbsent() {
        Assertions.assertThat(isPresent(BREADCRUMBS_SELECTOR))
                .as("Breadcrumbs should not be present")
                .isFalse();
    }

    public static void isBreadcrumbsAbsent(SoftAssertions softly) {
        softly.assertThat(isPresent(BREADCRUMBS_SELECTOR))
                .as("Breadcrumbs should not be present")
                .isFalse();
    }

    private static boolean isPresent(String selector) {
        IWebPresentationApiAdapter adapter =
                WebSuiteContext.getConfiguration().getPresentationApiAdapters().get(0);
        return adapter.exists(XPathSelector.of(selector), Gettable.FindPolicy.PRESENT);
    }
}
