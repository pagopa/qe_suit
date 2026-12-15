package it.pagopa.interop.web.purpose_template.infrastructure.suite.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.component.PurposeTemplateCatalogFilter;

@Url("${interop.web.base-url}/fruizione/catalogo-template-finalita")
public interface ConsumerPurposeTemplateCatalogPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label description();

    @XPath(".//input[@name='q']/ancestor::div[contains(@class, 'MuiFormControl-root')][1]")
    PurposeTemplateCatalogFilter nameFilter();

    @XPath("(.//input[@role='combobox'])[1]/ancestor::div[contains(@class, 'MuiFormControl-root')][1]")
    PurposeTemplateCatalogFilter creatorFilter();

    @XPath("(.//input[@role='combobox'])[2]/ancestor::div[contains(@class, 'MuiFormControl-root')][1]")
    PurposeTemplateCatalogFilter eServiceFilter();

    @XPath("(.//input[@role='combobox'])[3]/ancestor::div[contains(@class, 'MuiFormControl-root')][1]")
    PurposeTemplateCatalogFilter targetTenantKindFilter();

    @XPath(".//button[.='Cerca']")
    Button searchButton();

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

    default ConsumerPurposeTemplateCatalogPage setNameFilter(String name) {
        nameFilter().input().fill(name);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setCreatorFilter(String creator) {
        creatorFilter().input().fill(creator);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setEServiceFilter(String eService) {
        eServiceFilter().input().fill(eService);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setTargetTenantKindFilter(String targetTenantKind) {
        targetTenantKindFilter().input().fill(targetTenantKind);
        return this;
    }

    default String getTitle() {
        return title().read();
    }

    default String getDescription() {
        return description().read();
    }

    @Override
    default void assertLoaded() {
        title().readAndAssert("Tutti i template di finalità");
    }
}
