package it.pagopa.interop.web.purpose_template.infrastructure.suite.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Card;
import it.pagopa.infrastructure.suit.component.Alert;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.PageSize;
import it.pagopa.infrastructure.suit.component.Pagination;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.purpose_template.infrastructure.suite.component.PurposeTemplateCatalogCard;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

@Url("${interop.web.base-url}/fruizione/catalogo-template-finalita")
public interface ConsumerPurposeTemplateCatalogPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    @XPath(".//h1/following-sibling::p[contains(@class, 'MuiTypography-body1')] | .//h1/ancestor::div[1]/following-sibling::p[contains(@class, 'MuiTypography-body1')]")
    Label description();

    @XPath(".//input[@name='q']")
    TextField nameFilter();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Ente realizzatore']]//input[@role='combobox']")
    TextField creatorFilter();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Cerca per e-service']]//input[@role='combobox']")
    TextField eServiceFilter();

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Ente destinatario']]//input[@role='combobox']")
    TextField targetTenantKindFilter();

    interface ClickableElement extends Component, Clickable {
    }

    @XPath(".//div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Ente destinatario']]//input[@role='combobox']")
    ClickableElement targetTenantKindTrigger();

    @XPath(".//h1")
    ClickableElement pageHeaderArea();

    @XPath("//ul[@role='listbox' and (@id = //div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Ente destinatario']]//input[@role='combobox']/@aria-controls or @id = //div[contains(@class, 'MuiFormControl-root') and .//label[normalize-space()='Ente destinatario']]//input[@role='combobox']/@aria-owns)]//*[@role='option']")
    List<Label> targetTenantKindOptions();

    @XPath(".//form//button[@type='submit' and normalize-space()='Cerca']")
    Button searchButton();

    @XPath(".//p[contains(@class, 'MuiTypography-body2') and contains(normalize-space(), 'risultati')]")
    Label resultsCountLabel();

    @XPath(".//button[normalize-space()='Cancella tutto']")
    Button resetFiltersButton();

    @XPath(".//div[contains(@class, 'MuiCard-root')]")
    List<PurposeTemplateCatalogCard> catalogCards();

    @XPath(".//div[contains(@class, 'MuiAlert-root') and .//div[contains(@class, 'MuiAlert-message') and normalize-space()='Questa ricerca non ha prodotto risultati']]")
    Alert noResultsAlert();

    PageSize rowsPerPageSelector();

    Pagination pagination();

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

        @XPath(".//*[contains(@class, 'MuiTypography-root')][1]")
        Label nameFirstRow();

        @XPath(".//*[contains(@class, 'MuiTypography-root')][2]")
        Label nameSecondRow();

        @XPath(".//*[contains(@class, 'MuiButton-containedPrimary')]")
        Button viewButton();
    }

    default ConsumerPurposeTemplateCatalogPage setNameFilter(String name) {
        nameFilter().fill(name);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setCreatorFilter(String creator) {
        creatorFilter().fill(creator);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setEServiceFilter(String eService) {
        eServiceFilter().fill(eService);
        return this;
    }

    default ConsumerPurposeTemplateCatalogPage setTargetTenantKindFilter(String targetTenantKind) {
        targetTenantKindFilter().fill(targetTenantKind);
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
        PollingUtils.pollUntil(
                () -> "Tutti i template di finalità".equals(title().read()) && searchButton().exists(),
                loaded -> loaded,
                "Consumer Purpose Template Catalog page did not load within the expected time"
        );
    }
}
