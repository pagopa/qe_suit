package it.pagopa.send.suite.contract.stream;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.HttpContractStages;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.stream.infrastructure.StreamLegacyRequestFactory;
import it.pagopa.send.stream.infrastructure.StreamLegacyVersion;
import it.pagopa.send.stream.infrastructure.StreamLegacyVersions;
import it.pagopa.send.stream.infrastructure.config.StreamLegacyApiContractConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Contract test delle API pn-stream legacy v1.0 e v2.3-v2.9 ({@code pn-stream-api-external-older-version.yaml}).
 * Ogni factory esegue la stessa operazione su tutte le versioni di {@link StreamLegacyVersions}.
 * <p>
 * Con uno {@code streamId} inesistente le operazioni rispondono 404 (400 in v1.0), quindi ogni caso crea il
 * proprio stream; la PA ammette pochi stream attivi, percio' si rimuovono tutti prima di ogni creazione.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, StreamLegacyApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ResourceLock("pn-stream-active-streams")
public class StreamLegacyContractTest {

    private static final UserAlias OWNER = UserAlias.COMUNE_1;
    private static final Consumer<Response> OK = status(200);
    private static final Consumer<Response> VALIDATION_ERROR = status(400);
    private static final TargetExpression<ConsumeQuery> LAST_EVENT_ID = ConsumeQuery::getLastEventId;
    /**
     * Lo spec ammette qualunque titolo ({@code ^.*$}).
     */
    private static final List<FuzzScenario> TITLE_ACCEPTED = List.of(
            FuzzScenario.REPLACED_WITH_EMPTY_STRING,
            FuzzScenario.REPLACED_WITH_BLANK_STRING,
            FuzzScenario.REPLACED_WITH_SQL_INJECTION,
            FuzzScenario.REPLACED_WITH_URL_INJECTION
    );

    private final SendHttpContractValidator validator;
    private final StreamLegacyVersions versions;
    private final CurrentUserSession currentUserSession;
    private final UserProvider userProvider;

    public StreamLegacyContractTest(
            @Qualifier("streamLegacyHttpContractValidator") SendHttpContractValidator validator,
            StreamLegacyVersions versions,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.validator = validator;
        this.versions = versions;
        this.currentUserSession = currentUserSession;
        this.userProvider = userProvider;
    }

    @TestFactory
    Stream<DynamicTest> createEventStream() {
        return forEachVersion(this::createTests);
    }

    /**
     * Senza parametri il fuzzer non ha nulla da mutare: resta la sola risposta documentata.
     */
    @TestFactory
    Stream<DynamicTest> listEventStreams() {
        return versions.all().stream().map(version -> DynamicTest.dynamicTest(version.name() + " list", () -> {
            asOwner();
            version.list().get().then().statusCode(200);
        }));
    }

    @TestFactory
    Stream<DynamicTest> retrieveEventStream() {
        return forEachVersion(version -> onNewStream(version, version.retrieve()).tests());
    }

    @TestFactory
    Stream<DynamicTest> updateEventStream() {
        return forEachVersion(this::updateTests);
    }

    @TestFactory
    Stream<DynamicTest> disableEventStream() {
        return forEachVersion(version -> version.disable() == null
                ? Stream.empty()
                : onNewStream(version, version.disable()).tests());
    }

    @TestFactory
    Stream<DynamicTest> removeEventStream() {
        return forEachVersion(version -> onNewStream(version, version.remove()).tests());
    }

    /**
     * {@code lastEventId} vuoto: 400 come impone lo spec (38 cifre), anche se il servizio oggi risponde 200.
     */
    @TestFactory
    Stream<DynamicTest> consumeEventStream() {
        return forEachVersion(version -> onNewStream(version, version.consume())
                .queryParams(ConsumeQuery::new)
                .scenario(List.of(FuzzScenario.REPLACED_WITH_NULL, FuzzScenario.REMOVED), OK)
                .targets(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR, List.of(LAST_EVENT_ID))
                .targets(FuzzScenario.REPLACED_WITH_EMPTY_STRING, VALIDATION_ERROR, List.of(LAST_EVENT_ID))
                .targets(FuzzScenario.REPLACED_WITH_LONG_STRING, status(403), List.of(LAST_EVENT_ID))
                .tests());
    }

    @AfterAll
    void removeTestStreams() {
        removeAllStreams(versions.all().get(0));
    }

    private <C, U> Stream<DynamicTest> createTests(StreamLegacyVersion<C, U> version) {
        return validator.as(OWNER)
                .apiCall(version.create())
                .payload(() -> {
                    removeAllStreams(version);
                    return version.creationRequest().get();
                })
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(TITLE_ACCEPTED, OK, List.of(version.creationTitle()))
                .tests();
    }

    private <C, U> Stream<DynamicTest> updateTests(StreamLegacyVersion<C, U> version) {
        return validator.as(OWNER)
                .apiCall(version.update())
                .payload(version.updateRequest())
                .scenario(FuzzScenario.REPLACED_WITH_NULL, VALIDATION_ERROR)
                .targets(TITLE_ACCEPTED, OK, List.of(version.updateTitle()))
                .pathParams(() -> newStream(version))
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, status(version.notFound()))
                .tests();
    }

    private HttpContractStages.PathParamsStage<Map<String, Object>> onNewStream(StreamLegacyVersion<?, ?> version, Supplier<?> operation) {
        return validator.as(OWNER)
                .apiCall(operation)
                .pathParams(() -> newStream(version))
                .scenario(FuzzScenario.REPLACED_WITH_NIL_UUID, status(version.notFound()));
    }

    private Stream<DynamicTest> forEachVersion(Function<StreamLegacyVersion<?, ?>, Stream<DynamicTest>> tests) {
        return versions.all().stream().flatMap(version -> tests.apply(version).map(test -> DynamicTest.dynamicTest(
                version.name() + " " + test.getDisplayName(), test.getTestSourceUri().orElse(null), test.getExecutable())));
    }

    private Map<String, Object> newStream(StreamLegacyVersion<?, ?> version) {
        removeAllStreams(version);
        return Map.of("streamId", version.newStream());
    }

    /**
     * Gli stream rimasti sono di norma della versione in test, che si prova per prima.
     */
    private void removeAllStreams(StreamLegacyVersion<?, ?> first) {
        asOwner();
        versions.removeAllStreams(first);
    }

    private void asOwner() {
        currentUserSession.setUser(userProvider.resolve(OWNER));
    }

    private static Consumer<Response> status(int status) {
        return response -> response.then().statusCode(status);
    }

    /**
     * Parametri di query della lettura dello stream: il framework individua il bersaglio del fuzzing solo tramite getter,
     * non per chiave di una mappa.
     */
    public static class ConsumeQuery {
        public String getLastEventId() {
            return StreamLegacyRequestFactory.LAST_EVENT_ID;
        }
    }
}
