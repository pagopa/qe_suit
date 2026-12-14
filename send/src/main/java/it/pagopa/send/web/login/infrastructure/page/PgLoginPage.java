package it.pagopa.send.web.login.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Clickable;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.Button;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.utils.async.PollingUtils;
import org.assertj.core.api.Assertions;

import java.time.Duration;
import java.util.List;

/**
 * Pagina di login del portale imprese.
 * È anche la pagina su cui si atterra dopo l'uscita dal portale imprese: l'assertLoaded cerca il titolo
 * "Come vuoi accedere?" per testo, perché prima di arrivarci si passa da altre pagine.
 */
@Url("${url.notifiche.persona-giuridica.base}")
public interface PgLoginPage extends AbstractOneIdPage, Page {

    String TITLE = "Come vuoi accedere?";
    // SelfCare a volte resta sul caricamento senza mostrare le imprese dell'utente: si ricarica la pagina e si riprova
    Duration PARTIES_TIMEOUT = Duration.ofMinutes(1);
    Duration PARTIES_INTERVAL = Duration.ofSeconds(2);
    int PARTIES_ATTEMPTS = 3;

    @XPath("//h3[normalize-space()=\"" + TITLE + "\"]")
    Readable<String> title();

    // card delle imprese dell'utente nella pagina "Le tue imprese su SEND", una per ragione sociale
    @XPath("//*[starts-with(@data-testid,\"PartyItemContainer: \")]")
    List<Button> partyItems();

    @XPath("//button[normalize-space()=\"Accedi\"]")
    Clickable pgLoginButton();

    // riquadro del prodotto SEND dell'ambiente nella Panoramica dell'impresa
    @XPath("${selettore.login.pg.area-riservata-selettore-env}")
    Clickable reservedAreaEnvSelector();

    @Override
    default void loginWithSpid(User user) {
        AbstractOneIdPage.super.loginWithSpid(user);
        List<Button> parties = waitForParties(user);
        // con una sola impresa la card è già selezionata e coperta da un altro elemento: si sceglie solo tra più imprese
        if (parties.size() > 1) {
            parties.stream()
                    .filter(party -> party.read().lines().anyMatch(line -> line.strip().equals(user.getOrganization())))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Impresa " + user.getOrganization() + " non trovata tra quelle dell'utente"))
                    .click();
        }
        pgLoginButton().click();
        reservedAreaEnvSelector().click();
    }

    // l'utente ha sempre almeno un'impresa: si attende che SelfCare le mostri prima di sceglierla
    private List<Button> waitForParties(User user) {
        for (int attempt = 1; ; attempt++) {
            try {
                return PollingUtils.pollUntil(
                        this::partyItems,
                        items -> !items.isEmpty(),
                        PARTIES_TIMEOUT,
                        PARTIES_INTERVAL,
                        "Le imprese dell'utente " + user.getUsername() + " non compaiono su SelfCare");
            } catch (IllegalStateException e) {
                if (attempt == PARTIES_ATTEMPTS) {
                    throw e;
                }
                reload();
            }
        }
    }

    @Override
    default void assertLoaded() {
        title().readAndAssert(h -> Assertions.assertThat(h).isEqualTo(TITLE));
    }
}
