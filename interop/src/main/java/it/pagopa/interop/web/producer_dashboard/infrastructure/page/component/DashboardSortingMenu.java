package it.pagopa.interop.web.producer_dashboard.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Menu;

import java.util.List;

public interface DashboardSortingMenu extends Menu {

    @Override
    @XPath("//*[@role='menu' and @aria-labelledby = //button[@aria-expanded='true' and "
            + "(contains(normalize-space(.), 'Nome ') or contains(normalize-space(.), 'Percentuale ')"
            + " or contains(normalize-space(.), 'E-service fruiti ') or contains(normalize-space(.),"
            + " 'Chiamate giornaliere approvate ') or starts-with(normalize-space(.), 'Dal '))]/@id]"
            + "//*[@role='menuitem']")
    List<MenuListItem> menuListItems();
}
