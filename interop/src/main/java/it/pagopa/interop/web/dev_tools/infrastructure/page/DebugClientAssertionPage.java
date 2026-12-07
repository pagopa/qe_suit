package it.pagopa.interop.web.dev_tools.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Alert;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.TextField;
import it.pagopa.interop.web.debug_client_assertion.infrastructure.page.component.DebugRequestContentComponent;
import it.pagopa.interop.web.debug_client_assertion.infrastructure.page.component.DebugResultComponent;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.SoftAssertions;

@Url("${interop.web.base-url}/tool-sviluppo/debug-voucher")
public interface DebugClientAssertionPage extends Page {
    String CLIENT_ASSERTION_INPUT_ERROR_ID = "clientAssertion-error";
    String CLIENT_ASSERTION_INPUT_HELPER_TEXT_ID = "clientAssertion-infoLabel";
    String CLIENT_ID_INPUT_ERROR_ID = "clientId-error";
    String CLIENT_ID_INPUT_HELPER_TEXT_ID = "clientId-infoLabel";

    Breadcrumbs breadcrumbs();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[2]/div/div/h1")
    Label pageTitle();

    @XPath(".//h1/following::p[contains(@class, 'MuiTypography-body1')][1]")
    Label subtitle();

    @XPath("//*[@id=\"clientAssertion\"]")
    TextField clientAssertionInput();

    @XPath("//*[@id=\"dpopProof\"]")
    TextField dpopProofInput();

    @XPath("//*[@id=\"clientId\"]")
    TextField clientIdInput();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[3]/div[2]/div/form/div/button[2]")
    Button submitButton();

    Alert resultAlert();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[3]/div/div/div[1]/section[1]")
    DebugResultComponent debugResults();

    @XPath("//*[@id=\"interop-sidenav-main\"]/div/main/div/div[3]/div/div/div[1]/section[2]")
    DebugRequestContentComponent requestContent();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> {
                    String title = pageTitle().read();
                    return title != null && !title.isBlank();
                },
                isLoaded -> isLoaded,
                "Organization certifier attribute page did not load within the expected time"
        );
    }

    default void setClientAssertion(String clientAssertion) {
        if (clientAssertion != null)
            clientAssertionInput().writeAndAssert(clientAssertion);
    }

    default String getClientAssertionErrorMessage() {
        return clientAssertionInput().getErrorMessage(CLIENT_ASSERTION_INPUT_ERROR_ID);
    }

    default String getClientAssertionHelpText() {
        return clientAssertionInput().getHelperText(CLIENT_ASSERTION_INPUT_HELPER_TEXT_ID);
    }

    default String getClientIdErrorMessage() {
        return clientIdInput().getErrorMessage(CLIENT_ID_INPUT_ERROR_ID);
    }

    default String getClientIdHelpText() {
        return clientIdInput().getHelperText(CLIENT_ID_INPUT_HELPER_TEXT_ID);
    }

    default void setClientId(String clientId) {
        if (clientId != null)
            clientIdInput().writeAndAssert(clientId);
    }

    default void setDpopProof(String dpopProof) {
        if (dpopProof != null)
            dpopProofInput().writeAndAssert(dpopProof);
    }

    default void submitForm() {
        submitButton().click();
    }
}
