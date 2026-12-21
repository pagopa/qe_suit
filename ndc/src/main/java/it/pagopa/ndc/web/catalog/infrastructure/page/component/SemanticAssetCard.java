package it.pagopa.ndc.web.catalog.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.bootstrap.Card;
import it.pagopa.infrastructure.suit.component.bootstrap.Chip;
import it.pagopa.infrastructure.suit.component.bootstrap.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

/**
 * Result card of the catalogue: the smallest block that holds exactly one "Esplora" link.
 */
@XPath(".//*[count(.//a[normalize-space()='Esplora'])=1][not(parent::*[count(.//a[normalize-space()='Esplora'])=1])]")
public interface SemanticAssetCard extends Card {

    /**
     * The card heading. No parentheses here: the framework appends child selectors to the card selector with "/",
     * and a parenthesised step after "/" is not valid XPath 1.0.
     */
    String TITLE = ".//*[self::h2 or self::h3 or self::h4 or self::h5][1]";

    /** Type chip: Ontologia, Vocabolario controllato or Schema. */
    @XPath(".//*[not(*)][normalize-space()='Ontologia' or normalize-space()='Vocabolario controllato'"
            + " or normalize-space()='Vocabolario Controllato' or normalize-space()='Schema' or normalize-space()='Schema dati']")
    Chip typeBadge();

    @XPath(TITLE)
    Label title();

    @XPath(TITLE + "/following::*[text()[normalize-space()]][1]")
    Label description();

    /** NDC contributor (rights holder). */
    @XPath(TITLE + "/following::*[text()[normalize-space()]][2]")
    Label rightsHolder();

    /** First category; the others are behind {@link #moreCategoriesButton()}. */
    @XPath(TITLE + "/following::*[text()[normalize-space()]][3]")
    Chip firstCategory();

    /**
     * "+N" with the other categories in a tooltip, also from the keyboard (WI-2, Confluence row 2).
     * In the AS-IS portal "+N" is a plain text, so this button is not found there.
     */
    @XPath(".//button[starts-with(normalize-space(),'+')]")
    Button moreCategoriesButton();

    @XPath(".//a[normalize-space()='Esplora']")
    Link exploreLink();

    /** "Data di pubblicazione" in the new portal (WI-2), "A catalogo dal" in the AS-IS portal. */
    @XPath(".//*[normalize-space()='Data di pubblicazione' or normalize-space()='Publication date' or normalize-space()='A catalogo dal']")
    Label dateLabel();

    /** The date, e.g. "16/03/2026" (four-digit year in the new portal, WI-2). */
    @XPath(".//*[not(*)][contains(normalize-space(),'/')][string-length(translate(normalize-space(),'0123456789',''))=2]")
    Label date();
}
