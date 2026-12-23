package it.pagopa.interop.suite.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.adapter.selenium.SeleniumApiAdapter;
import it.frontend.e2e.framework.web.config.WebSuiteBuilder;
import it.frontend.e2e.framework.web.model.location.Url;
import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.infrastructure.suit.component.mui.Snackbar;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.infrastructure.security.bearer.BearerAuthProvider;
import it.pagopa.interop.common.eservice.application.EServiceUseCase;
import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.journey.application.InteropJourney;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.web.eservice.infrastructure.page.EServiceEditPage;
import it.pagopa.interop.web.infrastructure.SnackbarErrorText;
import it.pagopa.interop.web.infrastructure.config.suit.WebSuitConfig;
import it.pagopa.utils.RandomUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.remote.http.Contents;
import org.openqa.selenium.remote.http.Filter;
import org.openqa.selenium.remote.http.HttpMethod;
import org.openqa.selenium.remote.http.HttpResponse;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@EnabledIfSystemProperty(named = "interop.integration.personal-data-snackbar", matches = "true")
@RequiredArgsConstructor
class WebIntegrationEServicePersonalDataTest {
    private static final String DESCRIPTION = "Codice fiscale di prova: RSSMRA80A01H501U";
    private static final String EXPECTED_MESSAGE = "Non puoi inserire un codice fiscale nel campo "
            + "\u201cDescrizione dell\u2019e-service\u201d. Modifica il testo e riprova.";

    private final InteropJourney journey;
    private final EServiceUseCase eServiceUseCase;
    private final CurrentChannel<Channel> currentChannel;
    private final AuthSession authSession;
    private final BearerAuthProvider bearerAuthProvider;
    private final WebSuitConfig webSuitConfig;
    private final Environment environment;
    private final ObjectMapper objectMapper;

    /* FIXME 11/12/2026: al momento si ottiene errore "You are using a no-op implementation of the CDP"
    *   La casistica è comunque coperta dal test e2e frontend [ESERVICE_DPIA_01_FE], dunque questo
    *   test non è fondamentale. Potrà eventualmente essere rimosso se ritenuto superfluo. */
    @Tag("ignore")
    @Test
    void showsThePersonalDataErrorReturnedByTheSavePatch() throws Exception {
        var producer = Tenant.COMUNE_DI_MILANO;
        var admin = User.getTenantAdmin(producer);
        var previousChannel = currentChannel.getCurrentChannel();
        currentChannel.setCurrentChannel(Channel.BFF);
        try (var session = authSession.snapshot()) {
            var service = journey.withProducer(producer, admin)
                    .createEService(command -> command.name(RandomUtils.randomAlphanumericName("snackbar-pii", 15))
                            .description("Descrizione iniziale di prova"))
                    .get(EService.class);
            try (AutoCloseable cleanup = () -> eServiceUseCase.deleteEService(service)) {
                verifySnackbar(service, bearerAuthProvider.getToken(admin, producer));
            }
        } finally {
            currentChannel.setCurrentChannel(previousChannel);
        }
    }

    private void verifySnackbar(EService service, String token) throws Exception {
        var draft = service.findDraftDescriptor().orElseThrow();
        var bff = environment.getRequiredProperty("interop.api.base-url.bff").replaceFirst("/+$", "");
        var save = URI.create(bff + "/eservices/" + service.getId());
        var problem = objectMapper.createObjectNode()
                .put("type", "about:blank")
                .put("title", "Personal data rejected")
                .put("status", 400)
                .put("userMessage", EXPECTED_MESSAGE);
        problem.putArray("errors").addObject()
                .put("code", "001-0079")
                .put("detail", "Personal data rejected in description");
        String responseBody = objectMapper.writeValueAsString(problem);
        List<String> submissions = new CopyOnWriteArrayList<>();
        List<HttpMethod> unexpectedWrites = new CopyOnWriteArrayList<>();

        var settings = BrowserSettings.of(
                "CHROME",
                webSuitConfig.isHeadless(),
                webSuitConfig.getDownloadDirectory(),
                webSuitConfig.getArguments(),
                webSuitConfig.getWaits().toSettings()
        );
        var adapter = new SeleniumApiAdapter(settings);
        try (AutoCloseable closeBrowser = adapter::close;
             var interceptor = adapter.interceptNetwork(stubSave(save, responseBody, submissions, unexpectedWrites))) {
            adapter.navigateTo(Url.of(environment.getRequiredProperty("interop.web.catalog")));
            adapter.setLocalStorageItem("token", token);
            var browser = WebSuiteBuilder.builder()
                    .withAdapter(() -> adapter)
                    .withLocationResolver(location -> Url.of(environment.resolvePlaceholders(location)))
                    .build();
            var page = browser.bind(EServiceEditPage.class);
            var snackbar = browser.bind(Snackbar.class);
            page.navigateTo(service.getId().toString(), draft.getId().toString());
            page.assertLoaded();
            page.generalDataForm().setEServiceDescription(DESCRIPTION);
            page.saveDraftAndProceed();

            assertThat(SnackbarErrorText.mainMessage(snackbar.getErrorMessage())).isEqualTo(EXPECTED_MESSAGE);
            assertThat(unexpectedWrites).as("Unexpected browser writes under the BFF e-service endpoint").isEmpty();
            assertThat(submissions).hasSize(1);
            assertThat(objectMapper.readTree(submissions.get(0)).path("description").asText())
                    .isEqualTo(DESCRIPTION);
        }
    }

    private static Filter stubSave(URI save, String responseBody, List<String> submissions,
                                   List<HttpMethod> unexpectedWrites) {
        String servicePath = save.getPath().substring(0, save.getPath().lastIndexOf('/'));
        return next -> request -> {
            var uri = URI.create(request.getUri());
            var method = request.getMethod();
            var path = uri.getPath();
            boolean mutation = method == HttpMethod.PATCH || method == HttpMethod.PUT || method == HttpMethod.DELETE
                    || (method == HttpMethod.POST && path != null
                    && (path.equals(servicePath) || path.startsWith(servicePath + "/")));
            if (!mutation) {
                return next.execute(request);
            }
            if (method != HttpMethod.PATCH || !save.getPath().equals(path)
                    || !save.getAuthority().equals(uri.getAuthority()) || !save.getScheme().equals(uri.getScheme())) {
                unexpectedWrites.add(method);
                return new HttpResponse().setStatus(405);
            }
            submissions.add(Contents.string(request));
            return new HttpResponse().setStatus(400)
                    .addHeader("Content-Type", "application/problem+json; charset=UTF-8")
                    .setContent(Contents.utf8String(responseBody));
        };
    }
}
