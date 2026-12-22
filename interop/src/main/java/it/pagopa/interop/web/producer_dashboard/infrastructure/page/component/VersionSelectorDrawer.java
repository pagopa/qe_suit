package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Drawer;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.Menu;

import java.util.List;

/** Selection of another e-service version (D9, D10, D11 and Monitoraggio). */
@XPath("//*[contains(@class, 'MuiDrawer-root') and .//*[normalize-space(text())='Vedi un’altra versione dell’e-service']]")
public interface VersionSelectorDrawer extends Drawer {

    @XPath(".//*[@role='combobox' and contains(concat(' ', normalize-space(@aria-labelledby), ' '), concat(' ', //label[normalize-space(.)='Seleziona versione']/@id, ' '))]")
    Button versionSelect();

    @XPath("//*[@role='listbox' and contains(concat(' ', normalize-space(@aria-labelledby), ' '), concat(' ', //label[normalize-space(.)='Seleziona versione']/@id, ' '))]//*[@role='option']")
    List<Menu.MenuListItem> versionOptions();

    // MUI renders the select menu in a portal outside the drawer. It can still intercept
    // pointer input while its exit transition runs, even after aria-expanded becomes false.
    @XPath("//*[@role='listbox' and contains(concat(' ', normalize-space(@aria-labelledby), ' '), concat(' ', //label[normalize-space(.)='Seleziona versione']/@id, ' '))]/ancestor::*[contains(concat(' ', normalize-space(@class), ' '), ' MuiPopover-root ')][1]")
    Label versionMenuPopup();

    @XPath(".//button[starts-with(normalize-space(.), 'Vai alla versione')]")
    Button confirmButton();
}
