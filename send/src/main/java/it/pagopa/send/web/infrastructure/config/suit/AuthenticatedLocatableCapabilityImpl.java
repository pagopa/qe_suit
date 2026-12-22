package it.pagopa.send.web.infrastructure.config.suit;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.capability.impl.LocatableCapabilityImpl;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.application.context.BrowserContext;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.web.login.infrastructure.DynamicUserTokenProvider;
import it.pagopa.send.web.login.infrastructure.WebSelfCareSessionPayloadFactory;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
public class AuthenticatedLocatableCapabilityImpl extends LocatableCapabilityImpl {

    private static final String SESSION_STORAGE_KEY = "user";
    private static final int MAX_SESSION_WRITES = 3;

    private final IWebPresentationApiAdapter adapter;
    private final CurrentUserSession currentUserSession;
    private final BrowserContext browserContext;
    private final WebSelfCareSessionPayloadFactory sessionPayloadFactory;
    private final DynamicUserTokenProvider tokenProvider;

    public AuthenticatedLocatableCapabilityImpl(
            IWebPresentationApiAdapter adapter,
            CurrentUserSession currentUserSession,
            BrowserContext browserContext,
            WebSelfCareSessionPayloadFactory sessionPayloadFactory,
            DynamicUserTokenProvider tokenProvider
    ) {
        super(adapter);
        this.adapter = adapter;
        this.currentUserSession = currentUserSession;
        this.browserContext = browserContext;
        this.sessionPayloadFactory = sessionPayloadFactory;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public void navigateTo(String... pathParams) {
        Url targetUrl = resolveUrl(pathParams, urlSupplier.get().getUrl());

        // Nessun utente noto: pagine del flusso SPID reale (OneIdPage, PfLoginPage, ...),
        // navigazione semplice senza toccare il sessionStorage.
        if (!currentUserSession.hasUser()) {
            adapter.navigateTo(targetUrl);
            browserContext.setCurrentUrl(targetUrl);
            return;
        }

        User currentUser = currentUserSession.getUser();
        String sessionToken = sessionTokenFor(currentUser);
        String sessionPayload = buildSessionPayload(currentUser, sessionToken);

        // consenso ai cookie già dato, prima che la pagina si apra: il banner OneTrust non compare e non ne copre i comandi
        adapter.setCookie(URI.create(targetUrl.getUrl()).getHost(), OneTrustBanner.CONSENT_COOKIE,
                Instant.now().truncatedTo(ChronoUnit.MILLIS).toString());

        // Il sessionStorage è legato all'origin corrente. Se il browser non è sul portale,
        // il payload verrebbe scritto sull'origin sbagliato.
        if (browserContext.getCurrentUrl() == null || !isOnPortalOf(targetUrl)) {
            adapter.navigateTo(targetUrl);
        }
        writeSession(sessionPayload);
        adapter.navigateTo(targetUrl);

        // Aperta senza sessione, la pagina rimanda al login, anche mentre si scrive: solo dopo l'ultima apertura
        // si sa se il portale ha trovato la sessione. Se manca, si riparte.
        for (int writes = 1; writes < MAX_SESSION_WRITES && !isOpenWithSession(targetUrl); writes++) {
            // solo il dominio: l'indirizzo del login può contenere dati della sessione
            log.warn("SESSIONE WEB: assente dopo l'apertura di {} (browser su {}), si riscrive (tentativo {} di {})",
                    hostOf(targetUrl), hostOf(adapter.getLocation()), writes + 1, MAX_SESSION_WRITES);
            adapter.navigateTo(targetUrl);
            writeSession(sessionPayload);
            adapter.navigateTo(targetUrl);
        }
        browserContext.setCurrentUrl(targetUrl);
    }

    private void writeSession(String sessionPayload) {
        adapter.setSessionStorageItem("lang", "it");
        adapter.setSessionStorageItem(SESSION_STORAGE_KEY, sessionPayload);
    }

    private boolean isOpenWithSession(Url url) {
        return isOnPortalOf(url) && adapter.getSessionStorageItem(SESSION_STORAGE_KEY).isPresent();
    }

    private boolean isOnPortalOf(Url url) {
        return hostOf(url).equals(hostOf(adapter.getLocation()));
    }

    private static String hostOf(Url url) {
        return URI.create(url.getUrl()).getHost();
    }

    private String sessionTokenFor(User user) {
        return tokenProvider.requireToken(user.getUsername());
    }

    private String buildSessionPayload(User user, String sessionToken) {
        return sessionPayloadFactory.build(user, sessionToken);
    }
}