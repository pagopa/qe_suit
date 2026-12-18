package it.pagopa.interop.web.eservice.infrastructure.suit.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.*;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.EServiceCatalogCard;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.infrastructure.suit.component.Tabs;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.AllEServicesPanel;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.EServiceCollectionView;
import it.pagopa.interop.web.eservice.infrastructure.suit.component.catalog.FeaturedEServicesPanel;
import it.pagopa.interop.web.infrastructure.config.suit.component.SideNav;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.catalog}")
public interface EServiceCatalogPage extends Page {

    String PAGE_TITLE = "Catalogo degli e-service";
    String PAGE_DESCRIPTION = "Esplora gli e-service che possono interessare al tuo ente, proposti in base agli attributi o alle novità, oppure cerca tra tutti gli e-service messi a disposizione su PDND.";
    String DESCRIPTION_LINK = "cerca tra tutti gli e-service";
    String TAB_FEATURED = "In evidenza";
    String TAB_ALL_ESERVICES = "Tutti gli e-service";

    SideNav sideNav();

    @XPath(".//h1")
    Label pageTitle();

    // La descrizione non ha un proprio elemento: è testo diretto del contenitore dell'header,
    // insieme al titolo h1 e al link "cerca tra tutti gli e-service". Usare pageDescriptionText() per il solo testo.
    @XPath(".//*[@data-testid='page-container-header']/parent::div")
    Label pageDescription();

    @XPath(".//div[@role='tablist']")
    Tabs eServiceTabs();

    // Campi di ricerca
    @XPath(".//label[@for='keyword']/parent::div[contains(@class,'MuiFormControl-root')]//input")
    TextField searchByName();

    @XPath(".//label[normalize-space()='Cerca per erogatore']/parent::div[contains(@class,'MuiFormControl-root')]//input")
    Dropdown searchByProvider();

    //Bottone di ricerca
    @XPath(".//button[.='Cerca']")
    Button searchButton();

    // Link nella descrizione che porta alla tab "Tutti gli e-service"
    @XPath(".//*[@data-testid='page-container-header']/parent::div/button[normalize-space()='" + DESCRIPTION_LINK + "']")
    Button pageDescriptionLink();

    /**
     * Testo della descrizione senza il titolo h1, con spazi normalizzati.
     */
    default String pageDescriptionText() {
        return pageDescription().read()
                .replace(pageTitle().read(), "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    //----------TAB---------
    @XPath(".//button[@role='tab'][normalize-space()='" + TAB_FEATURED + "']")
    Tabs.Tab featuredTab();

    @XPath(".//button[@role='tab'][normalize-space()='" + TAB_ALL_ESERVICES + "']")
    Tabs.Tab allEServicesTab();

    // Pannello "In evidenza": e-service in evidenza + sezione "Esempi pratici"
    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-featured')]")
    FeaturedEServicesPanel featuredPanel();

    // Pannello "Tutti gli e-service": ricerca, filtri, ordinamento, griglia e paginazione
    @XPath(".//div[@role='tabpanel'][contains(@id, '-P-allEServices')]")
    AllEServicesPanel allEServicesPanel();

    // Drawer del caso d'uso: renderizzato fuori da <main>, quindi selettore assoluto
    @XPath("//div[contains(@class, 'MuiDrawer-root')][.//p[contains(normalize-space(), 'collegati a questo caso')]]")
    UseCaseDrawer useCaseDrawer();

    // Drawer "Filtri avanzati": renderizzato fuori da <main>, quindi selettore assoluto
    @XPath("//div[contains(@class, 'MuiDrawer-root')][.//h5[normalize-space()='" + EServiceCatalogFiltersDrawer.TITLE + "']]")
    EServiceCatalogFiltersDrawer filtersDrawer();

    // Primo link del breadcrumb della pagina di dettaglio e-service ("Catalogo"), raggiunta da "Vai all'e-service"
    @XPath("(//nav[contains(@class, 'MuiBreadcrumbs-root')]//a)[1]")
    Link breadcrumbCatalogLink();

    // Pagina "Visualizza raccolta" (stessa SPA, raggiunta con "Vai alla raccolta"): contenuto di <main>
    @XPath(".//main")
    EServiceCollectionView collectionView();

    /**
     * Cerca il template nella tab "Tutti gli e-service" e apre la sua raccolta.
     */
    default void openCollection(String templateName) {
        search(templateName);
        allEServicesPanel().collectionCard(templateName).goToCollectionButton().click();
    }

    default void openFeaturedTab() {
        featuredTab().click();
    }

    default void openAllEServicesTab() {
        allEServicesTab().click();
    }

    default void search(String name) {
        openAllEServicesTab();
        allEServicesPanel().search(name);
    }

    default void assertCardWithHeadingExists(String titleFirstRow, String titleSecondRow) {
        boolean found = false;
        for (EServiceCatalogCard card : allEServicesPanel().cards()) {
            if (compareTruncatedValueWithFullValue(card.header().title().read(), titleFirstRow) &&
                    compareTruncatedValueWithFullValue(card.header().subtitle().read(), titleSecondRow)) {
                found = true;
                break;
            }
        }
        if (!found) {
            throw new AssertionError("No card found with the specified heading '" + titleFirstRow + "' and '" + titleSecondRow + "'");
        }
    }

    default boolean compareTruncatedValueWithFullValue(String truncatedValue, String fullValue) {
        String ellipsis = "...";
        if (!truncatedValue.endsWith(ellipsis)) {
            return truncatedValue.equalsIgnoreCase(fullValue);
        }
        return fullValue.toLowerCase().startsWith(
                truncatedValue.substring(0, truncatedValue.length() - ellipsis.length()).toLowerCase()
        );
    }

    /**
     * Criterio di pagina caricata:
     * Attende la comparsa del titolo h1, poi verifica titolo e due tab (la ricerca è visibile solo nella tab "Tutti gli e-service").
     */
    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "EService Catalog page did not load within the expected time"
        );
        pageTitle().readAndAssert(PAGE_TITLE);
        featuredTab().readAndAssert(TAB_FEATURED);
        allEServicesTab().readAndAssert(TAB_ALL_ESERVICES);
    }
}
