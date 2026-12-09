package it.pagopa.interop.web.infrastructure.config.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/**
 * Side navigation menu shared by all authenticated pages.
 * The root is located through a known entry so that the page content is never included.
 */
@XPath("//nav[.//p[normalize-space()='Catalogo e-service']]")
public interface SideNav extends Component {

    /**
     * Top-level entries in rendered order. Nested entries live in a collapsible container
     * outside the group's own item, so they are excluded here.
     */
    @XPath(".//li[not(ancestor::li) and not(ancestor::*[contains(@class, 'MuiCollapse-root')])]")
    List<SideNavItem> items();

    /**
     * Nested entries of the group currently open. Only call it right after expanding a group:
     * with no open group the list is empty and the lookup times out.
     */
    @XPath(".//*[contains(@class, 'MuiCollapse-root') and contains(@class, 'MuiCollapse-entered')]//li")
    List<SideNavItem> expandedEntries();

    /**
     * Horizontal separators between the menu sections.
     */
    @XPath(".//*[self::hr or contains(@class, 'MuiDivider-root')]")
    List<Component> dividers();

    @XPath(".//li[.//p[normalize-space()='Notifiche']]//*[contains(@class, 'MuiBadge-sidenav')]")
    Component notificationsBadge();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> exists(Gettable.FindPolicy.VISIBLE) && !items().isEmpty(),
                isLoaded -> isLoaded,
                "Side navigation did not load within the expected time"
        );
    }

    default SideNavItem item(String text) {
        return items().stream()
                .filter(i -> i.text().equals(text))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No side nav item with text: " + text));
    }
}
