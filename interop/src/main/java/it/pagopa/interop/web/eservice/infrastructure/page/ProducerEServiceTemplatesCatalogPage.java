package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Pagination;
import it.pagopa.infrastructure.suit.component.mui.TextField;
import it.pagopa.interop.web.eservice.infrastructure.page.component.EServiceTemplateCatalogCard;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;
import java.util.Optional;

@Url("${interop.web.base-url}/erogazione/catalogo-template")
public interface ProducerEServiceTemplatesCatalogPage extends Page {

    String EXPECTED_TITLE = "Tutti i template di e-service";

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label pageDescription();

    @XPath(".//input[@name='q']")
    TextField nameFilterInput();

    @XPath(".//input[@role='combobox']")
    TextField creatorFilterInput();

    @XPath(".//div[normalize-space(.)='Cerca per nome']/button")
    Button searchButton();

    @XPath(".//div[contains(@class, 'MuiAlert-root')]")
    Alert emptyStateAlert();

    List<EServiceTemplateCatalogCard> templateCards();

    Pagination pagination();

    default Optional<EServiceTemplateCatalogCard> findCardByTitle(String title) {
        return templateCards().stream()
                .filter(card -> title.equals(card.title().read()))
                .findFirst();
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> pageTitle().read(),
                EXPECTED_TITLE::equals,
                "Producer e-service templates catalog page is not loaded yet"
        );
    }
}

