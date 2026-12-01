package it.pagopa.interop.web.infrastructure.config.suit.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Link;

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
}
