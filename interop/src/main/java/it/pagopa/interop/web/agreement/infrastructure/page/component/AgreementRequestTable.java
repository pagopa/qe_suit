package it.pagopa.interop.web.agreement.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Alert;
import it.pagopa.infrastructure.suit.component.mui.PageSize;
import it.pagopa.infrastructure.suit.component.mui.Table;
import org.assertj.core.api.Assertions;

import java.util.Optional;

@XPath(".//table[contains(@class, 'MuiTable-root')]")
public interface AgreementRequestTable extends Table {

    @XPath(".//tr/td//div[contains(@class, 'MuiAlert-root')]")
    Optional<Alert> noResultsAlert();

    PageSize pageSize();

    @Override
    default void assertLoaded() {
        Assertions.assertThat(getColumnHeaders())
                .as("Intestazioni della tabella")
                .contains("E-service", "Erogatore", "Stato richiesta");
    }
}

