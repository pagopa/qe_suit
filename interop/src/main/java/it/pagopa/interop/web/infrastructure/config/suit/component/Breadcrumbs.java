package it.pagopa.interop.web.infrastructure.config.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Link;
import it.frontend.e2e.framework.core.capability.core.Gettable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.List;

/**
 * Navigation trail rendered by the page.
 */
@XPath(".//nav[contains(@class, 'MuiBreadcrumbs-root')]")
public interface Breadcrumbs extends Component {

    /**
     * Returns the breadcrumb entries in their rendered order.
     */
    @XPath(".//li[contains(@class, 'MuiBreadcrumbs-li')]")
    List<BreadcrumbItem> items();

    /**
     * Returns all anchor links rendered in the breadcrumb trail.
     */
    @XPath(".//li[contains(@class, 'MuiBreadcrumbs-li')]/a")
    List<Link> links();


    default String getLastItemText() {
        List<BreadcrumbItem> breadcrumbItems = items();
        if (breadcrumbItems.isEmpty()) {
            return null;
        }
        return breadcrumbItems.get(breadcrumbItems.size() - 1).read();
    }


    default String getPath() {
        List<BreadcrumbItem> breadcrumbItems = items();
        if (breadcrumbItems.isEmpty()) {
            return null;
        }

        StringBuilder pathBuilder = new StringBuilder();
        for (BreadcrumbItem item : breadcrumbItems) {
            if (!pathBuilder.isEmpty()) pathBuilder.append("/");
            pathBuilder.append(item.read());
        }
        return pathBuilder.toString();
    }

    default void softlyAssertOnlyMiddleItemsAreLinks() {
        assertSoftly(softly -> {
            softly.assertThat(exists(Gettable.FindPolicy.VISIBLE))
                    .as("Breadcrumbs should be visible")
                    .isTrue();
            var items = items();
            if (items.isEmpty()) {
                return;
            }

            if (items.size() == 1) {
                return;
            }

            softly.assertThat(items.get(items.size() - 1).link().exists(FindPolicy.PRESENT))
                    .as("Last breadcrumb item should not contain a link")
                    .isFalse();

            for (int i = 0; i < items.size() - 1; i++) {
                var item = items.get(i);
                softly.assertThat(item.link().exists(FindPolicy.PRESENT))
                        .as("First and Middle breadcrumb item '%s' should have exactly one link", item.read())
                        .isTrue();
                if (!item.link().exists(FindPolicy.PRESENT)) {
                    continue;
                }
                softly.assertThat(item.link().exists(Gettable.FindPolicy.CLICKABLE))
                        .as("First and Middle breadcrumb link '%s' should be clickable", item.read())
                        .isTrue();
                softly.assertThat(item.link().getHref())
                        .as("First and Middle breadcrumb link '%s' should have an href", item.read())
                        .isNotBlank();
            }
        });


    }
}
