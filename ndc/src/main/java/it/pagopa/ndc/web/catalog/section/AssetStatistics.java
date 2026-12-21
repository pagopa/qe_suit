package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.ndc.web.catalog.component.StatCard;

/** "Gli asset semantici di Schema": one statistic per type, with the increase on the previous year. */
@XPath(".//*[self::h2 or self::h3][normalize-space()='Gli asset semantici di Schema']/ancestor::*[.//*[normalize-space()='Schemi dati']][1]")
public interface AssetStatistics extends Component {

    @XPath(".//*[self::h2 or self::h3][normalize-space()='Gli asset semantici di Schema']")
    Label title();

    @XPath(".//*[normalize-space()='Vocabolari controllati']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard controlledVocabularies();

    @XPath(".//*[normalize-space()='Ontologie']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard ontologies();

    @XPath(".//*[normalize-space()='Schemi dati']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard dataSchemas();

    default int sumByType() {
        return controlledVocabularies().numericValue() + ontologies().numericValue() + dataSchemas().numericValue();
    }
}
