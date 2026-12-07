package it.pagopa.interop.web.infrastructure.config.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.utils.async.PollingUtils;

/**
 * Entry of the side navigation menu. Top-level entries may expose nested entries.
 */
public interface SideNavItem extends Component {

    @XPath("./descendant::p[contains(@class, 'MuiTypography-body1')][1]")
    Label label();

    /**
     * Link target of the entry, or null when the entry is only a group header.
     */
    @XPath("./descendant::a[1]")
    Link link();

    /**
     * Clickable header of the entry, used to expand a group.
     */
    @XPath("./descendant::*[@data-testid='sidebar-item-group-button'][1]")
    Button toggle();

    default boolean isGroup() {
        return toggle().exists(Gettable.FindPolicy.PRESENT);
    }

    default boolean isExpanded() {
        return toggle().get(Gettable.FindPolicy.PRESENT)
                .map(we -> "true".equals(we.getAttributes().get("aria-expanded")))
                .orElse(false);
    }

    /**
     * Opens the group (if not already open) and waits until aria-expanded becomes true.
     */
    default void expand() {
        if (!isExpanded()) {
            toggle().click();
        }
        PollingUtils.pollUntil(
                this::isExpanded,
                expanded -> expanded,
                "Side navigation group '" + text() + "' did not expand within the expected time"
        );
    }

    /**
     * Closes the group (if open) and waits until aria-expanded becomes false.
     */
    default void collapse() {
        if (isExpanded()) {
            toggle().click();
        }
        PollingUtils.pollUntil(
                () -> !isExpanded(),
                collapsed -> collapsed,
                "Side navigation group '" + text() + "' did not collapse within the expected time"
        );
    }

    default String text() {
        return label().read();
    }

    default String href() {
        return link().exists(it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy.PRESENT)
                ? link().getHref()
                : null;
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String text = text();
                    return text != null && !text.isBlank();
                },
                isLoaded -> isLoaded,
                "Side navigation entry did not load within the expected time"
        );
    }
}
