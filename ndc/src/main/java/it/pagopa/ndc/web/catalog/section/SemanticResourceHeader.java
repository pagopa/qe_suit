package it.pagopa.ndc.web.catalog.section;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.ndc.web.catalog.component.StatCard;

import java.util.List;

/**
 * Top of the catalogue page: breadcrumb, title, description and the total of semantic resources.
 * Its root is the smallest block that holds the title, the breadcrumb and the total.
 */
@XPath(".//h1/ancestor::*[.//nav[@aria-label='breadcrumb']][.//*[normalize-space()='Totale risorse semantiche']][1]")
public interface SemanticResourceHeader extends Component {

    @XPath(".//nav[@aria-label='breadcrumb']//li")
    List<Label> breadcrumbItems();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/following::*[normalize-space()][not(*)][1]")
    Label pageDescription();

    @XPath(".//*[normalize-space()='Totale risorse semantiche']/ancestor::*[contains(normalize-space(),'rispetto all')][1]")
    StatCard totalStatCard();
}
