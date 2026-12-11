package it.pagopa.send.web.login.infrastructure;

import it.frontend.e2e.framework.web.WebPresentationGateway;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserType;
import it.pagopa.send.web.login.infrastructure.page.AbstractOneIdPage;
import it.pagopa.send.web.login.infrastructure.page.OneIdPage;
import it.pagopa.send.web.destinatario_pf.infrastructure.page.NotificationPFPage;
import it.pagopa.send.web.login.infrastructure.page.PfLoginPage;
import it.pagopa.send.web.destinatario_pg.infrastructure.page.NotificationPage;
import it.pagopa.send.web.login.infrastructure.page.PgLoginPage;
import it.pagopa.send.web.mittente.infrastructure.page.DashboardPage;
import it.pagopa.send.web.partner_tecnologico.infrastructure.page.PtInstitutionsPage;
import it.pagopa.send.web.login.infrastructure.page.TenantSelectionPage;
import it.pagopa.send.web.login.infrastructure.page.component.OneTrustBanner;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;


/**
 * Azioni di login sul browser: nessun servizio esterno coinvolto, solo interazione con le pagine.
 * Due modalità: {@code loginAs*} attraversa l'intero flusso SPID; {@code force*Session} salta le
 * pagine di login e forza direttamente una sessione self-care nel sessionStorage, atterrando sulla
 * pagina finale (dashboard/notifiche) senza passare da OneIdPage/PgLoginPage/PfLoginPage.
 */
@Component
@RequiredArgsConstructor
public class LoginService {
    private static final String SESSION_STORAGE_KEY = "user";
    private static final String MITTENTE_BASE_URL = "url.notifiche.mittente.base";
    private static final String PARTNER_BASE_URL = "url.notifiche.partner-tecnologico.base";
    private static final String PF_BASE_URL = "url.notifiche.cittadino.base";
    private static final String PG_BASE_URL = "url.notifiche.persona-giuridica.base";

    private final WebPresentationGateway uiGateway;
    private final CurrentUserSession currentUserSession;
    private final TenantSelectionPage tenantSelectionPage;
    private final DashboardPage dashboardPage;
    private final NotificationPage notificationPage;
    private final NotificationPFPage notificationPFPage;
    private final WebSelfCareSessionPayloadFactory sessionPayloadFactory;
    private final DynamicUserTokenProvider tokenProvider;
    private final Environment environment;

    public void loginAsTenant(User tenant) {
        // dopo la scelta dell'ente si arriva sul portale mittente o, per un PT, sul BackOffice PT
        acceptCookiesInAdvance(MITTENTE_BASE_URL, PARTNER_BASE_URL);
        OneIdPage loginPage = uiGateway.bind(OneIdPage.class);
        loginPage.navigateTo();
        loginPage.loginWithSpid(tenant);
        tenantSelectionPage.selectComune(tenant.getOrganization());

        currentUserSession.setUser(tenant);
    }

    public void loginAsRecipient(String userType, User recipient) {
        AbstractOneIdPage loginPage = switch (userType) {
            case "PG" -> uiGateway.bind(PgLoginPage.class);
            default -> uiGateway.bind(PfLoginPage.class);
        };
        acceptCookiesInAdvance(recipientBaseUrl(userType));
        loginPage.navigateTo();
        loginPage.loginWithSpid(recipient);

        currentUserSession.setUser(recipient);
    }

    public void forceTenantSession(User tenant) {
        // prima di navigare: ogni navigazione riscrive il sessionStorage con l'utente della sessione
        currentUserSession.setUser(tenant);

        String payload = sessionPayloadFactory.build(tenant, sessionTokenFor(tenant));
        // il PT ha il suo portale, il BackOffice PT; una PA atterra sulla dashboard del portale mittente
        if (tenant.getType() == UserType.PT) {
            acceptCookiesInAdvance(PARTNER_BASE_URL);
            forceSession(payload, uiGateway.bind(PtInstitutionsPage.class));
        } else {
            acceptCookiesInAdvance(MITTENTE_BASE_URL);
            forceSession(payload, dashboardPage);
        }
    }

    public void forceRecipientSession(String userType, User recipient) {
        String payload = sessionPayloadFactory.build(recipient, sessionTokenFor(recipient));
        Page landingPage = "PG".equals(userType) ? notificationPage : notificationPFPage;
        currentUserSession.setUser(recipient);
        acceptCookiesInAdvance(recipientBaseUrl(userType));
        forceSession(payload, landingPage);
    }

    // Scrive, prima di aprire le pagine, il cookie che un portale salva quando si clicca "Accetta" sul banner dei
    // cookie: trovandolo, il portale non mostra il banner, che altrimenti coprirebbe i comandi della pagina.
    // Il cookie vale per un solo portale: va scritto per ciascuno di quelli in cui il login atterra.
    private void acceptCookiesInAdvance(String... baseUrlProperties) {
        for (String baseUrlProperty : baseUrlProperties) {
            String domain = OneTrustBanner.consentCookieDomain(environment.getRequiredProperty(baseUrlProperty));
            uiGateway.setCookie(domain, OneTrustBanner.CONSENT_COOKIE, OneTrustBanner.consentCookieValue());
        }
    }

    private static String recipientBaseUrl(String userType) {
        return "PG".equals(userType) ? PG_BASE_URL : PF_BASE_URL;
    }

    private String sessionTokenFor(User user) {
        return tokenProvider.requireToken(user.getUsername());
    }

    private void forceSession(String sessionPayload, Page landingPage) {
        landingPage.navigateTo();
        uiGateway.setSessionStorageItem(SESSION_STORAGE_KEY, sessionPayload);

        landingPage.navigateTo();
        landingPage.assertLoaded();
    }
}
