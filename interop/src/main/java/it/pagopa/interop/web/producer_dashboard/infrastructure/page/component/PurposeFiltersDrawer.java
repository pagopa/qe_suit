package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Drawer;
import it.pagopa.infrastructure.suit.component.Menu;
import it.pagopa.infrastructure.suit.component.Switch;

import java.util.List;

/** D11: filters by purpose state and inclusion of archived purposes. */
@XPath("//*[contains(@class, 'MuiDrawer-root') and .//*[normalize-space(text())='Filtri avanzati']]")
public interface PurposeFiltersDrawer extends Drawer {
    
    @XPath(".//*[@role='combobox' and contains(concat(' ', normalize-space(@aria-labelledby), ' '), concat(' ', //label[normalize-space(.)='Stato finalità']/@id, ' '))]")
    Button statesSelect();

    @XPath("//*[@role='listbox' and @aria-labelledby = //label[normalize-space(.)='Stato finalità']/@id]//*[@role='option']")
    List<Menu.MenuListItem> stateOptions();

    @XPath(".//label[normalize-space(.)='Includi finalità archiviate']"
            + "//*[contains(@class, 'MuiSwitch-root')]")
    Switch includeArchivedSwitch();

    @XPath(".//button[normalize-space(.)='Applica filtri']")
    Button applyFiltersButton();

    @XPath(".//button[normalize-space(.)='Rimuovi filtri']")
    Button removeFiltersButton();
}
