package it.pagopa.interop.web.eservice.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Component;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.infrastructure.suit.component.Label;
import it.pagopa.infrastructure.suit.component.Link;
import it.pagopa.interop.web.eservice.infrastructure.page.component.ProducerKeychainPublicKeyDetailsGeneralInfoSection;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.utils.async.PollingUtils;

import java.net.URI;

@Url("${interop.web.base-url}/erogazione/portachiavi/${keychainId}/chiavi-pubbliche/${keyId}")
public interface ProducerKeychainPublicKeyDetailsPage extends Page {
    String TITLE = ".//h1";
    String HEADER_BUTTON = "button[not(ancestor::section or ancestor::nav or ancestor::*[@role='dialog'])]";
    String ACTIONS = TITLE + "/ancestor::*[.//" + HEADER_BUTTON + "][1]//" + HEADER_BUTTON;
    String EXPECTED_BREADCRUMB =
            "Erogazione/Portachiavi erogatore/Gestisci portachiavi/Gestisci chiave pubblica del portachiavi";

    Breadcrumbs breadcrumbs();

    @XPath(TITLE)
    Label pageTitle();

    @XPath(ACTIONS)
    Button headerActions();

    @XPath(".//main//a[not(ancestor::nav) and contains(@href, '?tab=publicKeys')]")
    Link backToPublicKeysLink();

    @XPath(".//*[@role='alert' and contains(concat(' ', normalize-space(@class), ' '), ' MuiAlert-standardWarning ')]")
    Label orphanWarning();

    @XPath(".//body")
    Label documentBody();

    ProducerKeychainPublicKeyDetailsGeneralInfoSection generalInfoSection();

    @XPath(".//*[@role='dialog']")
    Component deleteDialog();

    @Override
    default void assertLoaded() {
        try {
            PollingUtils.pollUntil(
                    () -> breadcrumbs().exists(FindPolicy.VISIBLE)
                            && EXPECTED_BREADCRUMB.equals(breadcrumbs().getPath())
                            && pageTitle().exists(FindPolicy.VISIBLE),
                    Boolean.TRUE::equals,
                    "Dettaglio chiave non caricato: attesi breadcrumb corretto e titolo visibile"
            );
        } catch (IllegalStateException failure) {
            var location = documentBody().get(FindPolicy.PRESENT)
                    .map(body -> URI.create(body.getLocation().getUrl()).getPath())
                    .orElse("non disponibile");
            var breadcrumb = breadcrumbs().exists(FindPolicy.VISIBLE) ? breadcrumbs().getPath() : "assente";
            var heading = pageTitle().exists(FindPolicy.VISIBLE) ? pageTitle().read() : "assente";
            throw new IllegalStateException(
                    "Dettaglio chiave non caricato: path=%s, breadcrumb atteso=%s, breadcrumb rilevato=%s, h1=%s"
                            .formatted(location, EXPECTED_BREADCRUMB, breadcrumb, heading), failure);
        }
    }

}
