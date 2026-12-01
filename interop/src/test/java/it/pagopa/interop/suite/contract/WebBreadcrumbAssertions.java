package it.pagopa.interop.suite.contract;

import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.infrastructure.config.suit.component.BreadcrumbItem;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Shared contract assertions for breadcrumb navigation.
 */
final class WebBreadcrumbAssertions {

    private WebBreadcrumbAssertions() {
    }

    /**
     * Verifies that the breadcrumb trail is visible, its first and last entries are not links,
     * and every entry between them has exactly one clickable link with a non-blank destination.
     * Trails with fewer than three entries therefore have no linked middle entries to verify.
     *
     * @param breadcrumbs breadcrumb component to verify
     */
    static void assertOnlyMiddleItemsAreLinks(Breadcrumbs breadcrumbs) {
        assertThat(breadcrumbs.exists(Gettable.FindPolicy.VISIBLE))
                .as("Breadcrumbs should be visible")
                .isTrue();

        var items = breadcrumbs.items();
        if (items.isEmpty()) {
            return;
        }

        assertHasNoLinks(items.get(0), "First");

        if (items.size() == 1) {
            return;
        }

        assertHasNoLinks(items.get(items.size() - 1), "Last");

        for (int i = 1; i < items.size() - 1; i++) {
            var item = items.get(i);
            var links = item.links();
            assertThat(links)
                    .as("Middle breadcrumb item '%s' should have exactly one link", item.read())
                    .hasSize(1);

            var link = links.get(0);
            assertThat(link.exists(Gettable.FindPolicy.CLICKABLE))
                    .as("Middle breadcrumb link '%s' should be clickable", item.read())
                    .isTrue();
            assertThat(link.getHref())
                    .as("Middle breadcrumb link '%s' should have an href", item.read())
                    .isNotBlank();
        }
    }

    private static void assertHasNoLinks(BreadcrumbItem item, String position) {
        assertThat(item.links())
                .as("%s breadcrumb item should not have a link", position)
                .isEmpty();
    }
}
