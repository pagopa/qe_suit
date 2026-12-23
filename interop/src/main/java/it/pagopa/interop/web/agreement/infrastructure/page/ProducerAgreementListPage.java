package it.pagopa.interop.web.agreement.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Dropdown;
import it.pagopa.infrastructure.suit.component.Table;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import org.assertj.core.api.Assertions;

@Url("${interop.web.producer-agreement-list}")
public interface ProducerAgreementListPage extends Page {

    @XPath(".//h1[normalize-space(.)='Richieste di fruizione ricevute']")
    Readable<String> pageTitle();

    @XPath(".//label[normalize-space()='Cerca per e-service']/following::input[@role='combobox'][1]")
    Dropdown eServiceFilterInput();

    @XPath(".//label[normalize-space()='Cerca per fruitore']/following::input[@role='combobox'][1]")
    Dropdown consumerFilterInput();

    @XPath(".//label[normalize-space()='Stato della richiesta']/following::input[@role='combobox'][1]")
    Dropdown statusFilterInput();

    @XPath(".//button[.='Cerca']")
    Button searchButton();

    @XPath(".//table[contains(@class,'MuiTable-root')]")
    Table resultList();

    Breadcrumbs breadcrumbs();

    @XPath(".//p[strong and (contains(normalize-space(.), ' risultati') or contains(normalize-space(.), ' risultato'))]")
    Label resultsCount();

    @Override
    default void assertLoaded() {
        pageTitle().readAndAssert("Richieste di fruizione ricevute");
        Assertions.assertThat(breadcrumbs().getPath())
                .as("Breadcrumbs")
                .isEqualTo("Erogazione/Richieste ricevute");
    }
}
