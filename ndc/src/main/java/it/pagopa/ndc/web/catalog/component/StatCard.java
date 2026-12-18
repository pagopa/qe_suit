package it.pagopa.ndc.web.catalog.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;

/**
 * Statistic box: "Totale risorse semantiche" and the three boxes of "Gli asset semantici di Schema".
 * The root is resolved by the page from the visible title.
 */
public interface StatCard extends Component {

    /** The number alone, e.g. "424". */
    @XPath(".//*[not(*)][normalize-space()!=''][translate(normalize-space(),'0123456789','')='']")
    Label value();

    /** Growth on the previous year, e.g. "+121 (+39.9%)". Not sent by the API when the previous year is zero (WI-18). */
    @XPath(".//*[contains(.,'%')][not(.//*[contains(.,'%')])]")
    Label growth();

    @XPath(".//*[contains(normalize-space(),'rispetto all')][not(.//*[contains(normalize-space(),'rispetto all')])]")
    Label growthCaption();

    default int numericValue() {
        return Integer.parseInt(value().read().trim());
    }
}
