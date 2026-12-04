package it.pagopa.interop.web.purpose_template.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.utils.async.PollingUtils;


/**
 * Page Object per la pagina di elenco dei Template di Finalità: è il punto di
 * ingresso da cui un Ente Fruitore può servirsi di una finalità agevolata
 * usando un template finalità.
 */
@Url("${interop.web.purpose-template-catalog}")
public interface ConsumerPurposeTemplateCatalogPage extends Page {

    @XPath(".//h1")
    Readable<String> pageTitle();

    @XPath(".//*[contains(@class, 'MuiCard-root')]")
    PurposeTemplateCard purposeTemplateCard();

    interface PurposeTemplateCard extends Card {
        @XPath(".//h6")
        Label title();

        @XPath(".//*[contains(@class, 'MuiCardHeader-content')]")
        Label header();

        @XPath(".//*[contains(@class, 'MuiCardActions-root')]")
        PurposeTemplateCardFooter footer();
    }

    interface PurposeTemplateCardFooter extends Card {
        // TODO il nome su 2 righe può cambiare gli xpath

        @XPath(".//*[contains(@class, 'MuiTypography-root')][1]")
        Label nameFirstRow();

        @XPath(".//*[contains(@class, 'MuiTypography-root')][2]")
        Label nameSecondRow();

        @XPath(".//*[contains(@class, 'MuiButton-containedPrimary')]")
        Button viewButton();
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                name -> name.equals("Compilazione agevolata delle finalità"),
                "Purpose Template Catalog Page is not loaded yet. Page title is blank."
        );
        purposeTemplateCard().assertLoaded();
    }
}
