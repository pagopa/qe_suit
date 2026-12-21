package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Drawer;
import it.pagopa.infrastructure.suit.component.mui.Menu;
import it.pagopa.infrastructure.suit.component.mui.Switch;
import it.pagopa.utils.async.PollingUtils;

import java.util.List;

/** D11: filters by purpose state and inclusion of archived purposes. */
@XPath("//*[contains(@class, 'MuiDrawer-root') and .//*[normalize-space(text())='Filtri avanzati']]")
public interface PurposeFiltersDrawer extends Drawer {
    
    @XPath(".//*[@role='combobox' and contains(concat(' ', normalize-space(@aria-labelledby), ' '), concat(' ', //label[normalize-space(.)='Stato finalità']/@id, ' '))]")
    Button statesSelect();

    @XPath("//*[@role='listbox' and @aria-labelledby = //label[normalize-space(.)='Stato finalità']/@id]//*[@role='option']")
    List<Menu.MenuListItem> stateOptions();

    @XPath("//*[@role='listbox' and @aria-labelledby = //label[normalize-space(.)='Stato finalità']/@id]//*[@role='option' and @aria-selected='true']")
    List<Menu.MenuListItem> selectedStateOptions();

    @XPath("//*[contains(@class, 'MuiPopover-root') and .//*[@role='listbox' and @aria-labelledby = //label[normalize-space(.)='Stato finalità']/@id]]"
            + "/*[contains(@class, 'MuiBackdrop-root')]")
    Clickable statesMenuBackdrop();

    default void closeStatesMenu() {
        statesMenuBackdrop().click();
        PollingUtils.pollUntil(() -> statesSelect().get(FindPolicy.PRESENT)
                        .map(element -> element.getAttributes().get("aria-expanded")).orElse("true"),
                "false"::equals, "Il menu Stato finalità non si è chiuso");
    }

    @XPath(".//label[normalize-space(.)='Includi finalità archiviate']"
            + "//*[contains(@class, 'MuiSwitch-root')]")
    Switch includeArchivedSwitch();

    @XPath(".//button[normalize-space(.)='Applica filtri']")
    Button applyFiltersButton();

    @XPath(".//button[normalize-space(.)='Rimuovi filtri']")
    Button removeFiltersButton();
}
