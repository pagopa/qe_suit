package it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog_detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Drawer;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;

public interface CatalogEServicePurposeTemplatesFiltersDrawer extends Drawer {

    @XPath(".//*[self::h2 or self::h6 or contains(@class,'MuiTypography-root')][normalize-space(.)='Filtri avanzati']")
    Label title();

    @XPath(".//*[self::p or self::span][normalize-space(.)='Usa i filtri per una ricerca più specifica.']")
    Label subtitle();

    @XPath(".//*[contains(@class,'MuiFormControl-root')][.//label[normalize-space(.)='Destinatario']]//input")
    TextField recipientFilter();

    @XPath(".//button[normalize-space(.)='Rimuovi filtri']")
    Button resetFiltersButton();

    @XPath(".//button[normalize-space(.)='Applica filtri']")
    Button applyFiltersButton();

    @XPath(".//button[@aria-label='Chiudi il drawer' or @aria-label='Chiudi']")
    Button closeDrawerButton();
}

