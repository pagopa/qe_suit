package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;
import it.pagopa.infrastructure.suit.component.mui.*;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.DelayUtils;
import it.pagopa.utils.async.PollingUtils;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Url("${interop.web.base-url}/erogazione/richieste${queryParams}")
public interface AgreementProducerPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label pageDescription();

    @XPath(".//label[normalize-space()='Cerca per e-service']/following::input[@role='combobox'][1]")
    TextField eServiceFilterInput();

    @XPath(".//label[normalize-space()='Cerca per fruitore']/following::input[@role='combobox'][1]")
    TextField consumerFilterInput();

    @XPath(".//label[normalize-space()='Stato della richiesta']/following::input[@role='combobox'][1]")
    TextField statusFilterInput();

    @XPath(".//form//button[@type='submit' and normalize-space(.)='Cerca']")
    Button search();

    @XPath(".//table[contains(@class, 'MuiTable-root')]")
    Table agreementsTable();

    @XPath(".//tbody[contains(@class, 'MuiTableBody-root')]//tr[contains(@class, 'MuiTableRow-root')]")
    List<AgreementRow> agreementRows();

    @XPath(".//nav[contains(@class, 'MuiPagination-root')]")
    Pagination pagination();

    PageSize rowsPerPageSelector();

    @XPath("//ul[@role='listbox']/li[@role='option']")
    List<Label> autocompleteOptions();

    @XPath("//*[contains(@class,'MuiPaper-root') ]")
    Label noResultMessage();

    default AgreementRow findAgreementRow(String eserviceName, String version) {
        String expectedLabel = eserviceName + ", v. " + version;
        eServiceFilterInput().write(eserviceName);
        DelayUtils.waitFor(Duration.ofSeconds(3));
        eServiceFilterInput().write("" + Keys.ARROW_DOWN + Keys.ENTER);
        search().click();
        DelayUtils.waitFor(Duration.ofSeconds(3));
        return PollingUtils.pollUntil(
                () -> agreementRows().stream()
                        .filter(row -> !row.cellComponents().isEmpty()
                                && row.cellComponents().get(0).read().trim().equals(expectedLabel))
                        .findFirst(),
                Optional::isPresent,
                Duration.ofSeconds(15),
                Duration.ofMillis(500),
                "Agreement row not found for e-service: " + expectedLabel
        ).orElseThrow();
    }

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Producer Agreements List page did not load within the expected time"
        );
    }

    @XPath(".//tr[contains(@class, 'MuiTableRow-root')]")
    interface AgreementRow extends TableRow {

        Chip statusChip();

        @XPath(".//a[@aria-label='Visualizza']")
        Link inspectLink();
    }
}

