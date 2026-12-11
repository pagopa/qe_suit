package it.pagopa.interop.web.eservice.infrastructure.suit.component.detail;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;

import java.util.List;

/**
 * Drawer "Filtri avanzati" della tab "Template finalità" del dettaglio e-service.
 * Testi attesi dal Figma (p34, fonte di verità); selettori di interazione dall'HTML reale (autocomplete MUI).
 */
public interface EServicePurposeTemplatesFiltersDrawer extends Component {

    // Testi Figma
    String TITLE = "Filtri avanzati";
    String DESCRIPTION = "Usa i filtri per una ricerca più specifica.";
    String SECTION_TARGET_TENANT = "Ente destinatario";
    String BTN_REMOVE_FILTERS = "Rimuovi filtri";
    String BTN_APPLY_FILTERS = "Applica filtri";
    // Opzione per le PA (testo dal Figma, colonna "Destinatario" della tabella p33): confronto per contenuto
    String TARGET_TENANT_PA = "Pubbliche amministrazioni";

    @XPath(".//h5[normalize-space()='" + TITLE + "']")
    Label title();

    @XPath(".//p[normalize-space()='" + DESCRIPTION + "']")
    Label description();

    // Etichetta del campo di filtro (autocomplete): letta e confrontata con il testo del Figma
    @XPath(".//label[contains(@class, 'MuiInputLabel-root')]")
    Label targetTenantTitle();

    // Interazione indipendente dall'etichetta: freccia dell'autocomplete del drawer
    @XPath(".//input[@role='combobox']/following::button[@aria-label='Open the dropdown menu'][1]")
    Button targetTenantDropdownButton();

    // Opzioni della tendina: listbox MUI renderizzato fuori dal drawer, legato all'input del drawer tramite aria-controls
    // (un selettore generico prenderebbe il listbox nascosto di un altro campo della pagina)
    String TARGET_TENANT_OPTIONS_XPATH = "//*[@id = //div[contains(@class, 'MuiDrawer-root')]//input[@role='combobox']/@aria-controls]"
            + "//*[@role='option']";

    @XPath(TARGET_TENANT_OPTIONS_XPATH)
    List<Button> targetTenantOptions();

    // Prima opzione: elemento singolo, letto con i retry del framework per attendere il caricamento
    @XPath("(" + TARGET_TENANT_OPTIONS_XPATH + ")[1]")
    Label firstTargetTenantOption();

    @XPath(".//button[normalize-space()='" + BTN_REMOVE_FILTERS + "']")
    Button removeFiltersButton();

    @XPath(".//button[normalize-space()='" + BTN_APPLY_FILTERS + "']")
    Button applyFiltersButton();

    default void openTargetTenantOptions() {
        targetTenantDropdownButton().click();
        firstTargetTenantOption().read();
    }

    /**
     * Seleziona la prima opzione del filtro destinatario e applica i filtri.
     */
    default void applyFirstTargetTenantFilter() {
        openTargetTenantOptions();
        targetTenantOptions().get(0).click();
        applyFiltersButton().click();
    }

    /**
     * Seleziona l'opzione del filtro destinatario che contiene il testo indicato e applica i filtri.
     */
    default void applyTargetTenantFilter(String option) {
        openTargetTenantOptions();
        targetTenantOptions().stream()
                .filter(item -> item.read() != null && item.read().contains(option))
                .findFirst()
                .orElseThrow(() -> new java.util.NoSuchElementException("Opzione del filtro destinatario non trovata: " + option))
                .click();
        applyFiltersButton().click();
    }
}
