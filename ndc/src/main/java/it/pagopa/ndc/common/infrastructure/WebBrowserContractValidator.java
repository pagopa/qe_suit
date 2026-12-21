package it.pagopa.ndc.common.infrastructure;

import it.pagopa.infrastructure.contract.browser.WebContractStages;
import it.pagopa.infrastructure.contract.browser.WebContractValidator;
import org.springframework.core.env.Environment;

import java.util.Objects;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Validator dei contract test WEB di NDC. Il portale è pubblico: i test girano come visitatore, senza login.
 */
public class WebBrowserContractValidator {

    static final String BASE_URL_PROPERTY = "ndc.web.base-url";

    private final WebContractValidator delegate;
    private final Environment environment;

    public WebBrowserContractValidator(WebContractValidator delegate, Environment environment) {
        this.delegate = Objects.requireNonNull(delegate);
        this.environment = Objects.requireNonNull(environment);
    }

    /**
     * Esegue i test come visitatore anonimo. Se {@code ndc.web.base-url} non è impostata (ad esempio
     * l'ambiente non è ancora disponibile) lo scenario viene saltato invece di fallire.
     */
    public WebContractStages.UserStage asVisitor() {
        return delegate.withContext(() -> assumeTrue(
                !environment.getProperty(BASE_URL_PROPERTY, "").isBlank(),
                BASE_URL_PROPERTY + " non impostata"
        ));
    }
}
