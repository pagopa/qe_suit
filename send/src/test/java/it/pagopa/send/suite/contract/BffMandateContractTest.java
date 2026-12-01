package it.pagopa.send.suite.contract;

import io.restassured.response.Response;
import it.pagopa.infrastructure.contract.http.TargetExpression;
import it.pagopa.infrastructure.fuzzing.FuzzScenario;
import it.pagopa.send.TestBootApp;
import it.pagopa.send.bff.delegation.infrastructure.BffMandateRequestFactory;
import it.pagopa.send.bff.infrastructure.config.BffMandateApiContractConfig;
import it.pagopa.send.common.delegation.application.DelegationUseCase;
import it.pagopa.send.common.delegation.domain.Delegation;
import it.pagopa.send.common.delegation.infrastructure.factory.DelegationRequestFactory;
import it.pagopa.send.common.infrastructure.config.JunitContextConfig;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.user.domain.User;
import it.pagopa.send.common.user.domain.UserAlias;
import it.pagopa.send.common.user.domain.UserProvider;
import it.pagopa.send.generated.openapi.clients.mandate.ApiClient;
import it.pagopa.send.generated.openapi.clients.mandate.model.BffAcceptRequest;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static it.pagopa.send.bff.infrastructure.config.BffMandateApiContractConfig.SUCCESS_STATUS_CODES;
import static org.hamcrest.Matchers.in;
import static org.hamcrest.Matchers.is;

/**
 * Contract test di <strong>fuzzing</strong> sulle API delle deleghe del BFF ({@code api-external-pn-bff-recipient-mandate}):
 * partendo da una richiesta valida, il validator genera una mutazione per volta di payload, path e query param e
 * verifica la risposta secondo {@code mandateApiContractPolicy} o i {@code targets} dichiarati qui.
 * <p>
 * Le verifiche di platea (PA respinta con 403, PF/PG ammesse) stanno in
 * {@code suite.authorization.bff.BffRecipientAuthorizationContractTest}: qui ogni chiamata usa un'utenza già ammessa
 * all'operazione e non ci sono asserzioni sul 403.
 * <p>
 * Le precondizioni usano una coppia dedicata ({@code USER_2} delegante, {@code IMPRESA_2} delegata), distinta da
 * quella con la delega attiva stabile dei test del delegato ({@code USER_1}/{@code IMPRESA_1}). Una delega accettata
 * da una mutazione cambia stato, quindi ogni caso si prepara la propria delega revocando quella precedente: le factory
 * condividono la coppia e sono serializzate con {@link ResourceLock}.
 */
@SpringBootTest(
        classes = {TestBootApp.class, JunitContextConfig.class, BffMandateApiContractConfig.class},
        properties = "spring.profiles.include=junit"
)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@ResourceLock("mandate-USER_2-IMPRESA_2")
public class BffMandateContractTest {

    private static final UserAlias DELEGATOR = UserAlias.USER_2;
    private static final UserAlias DELEGATE = UserAlias.IMPRESA_2;
    private static final String MANDATE_ID = "mandateId";

    private final ApiClient apiClient;
    private final SendHttpContractValidator validator;
    private final BffMandateRequestFactory requestFactory;
    private final DelegationRequestFactory delegationRequestFactory;
    private final DelegationUseCase delegationUseCase;
    private final UserProvider userProvider;

    public BffMandateContractTest(
            @Qualifier("mandateContractApiClient") ApiClient apiClient,
            @Qualifier("mandateSendHttpContractValidator") SendHttpContractValidator validator,
            BffMandateRequestFactory requestFactory,
            DelegationRequestFactory delegationRequestFactory,
            DelegationUseCase delegationUseCase,
            UserProvider userProvider
    ) {
        this.apiClient = apiClient;
        this.validator = validator;
        this.requestFactory = requestFactory;
        this.delegationRequestFactory = delegationRequestFactory;
        this.delegationUseCase = delegationUseCase;
        this.userProvider = userProvider;
    }

    // ===========================
    // POST /bff/v1/mandate
    // ===========================

    @TestFactory
    Stream<DynamicTest> createMandate() {
        return validator.as(DELEGATOR)
                .apiCall(() -> apiClient.mandate().createMandateV1())
                .payload(() -> {
                    clearMandate();
                    return requestFactory.creationRequest(delegate());
                })
                .tests();
    }

    // ===========================
    // PATCH /bff/v1/mandate/{mandateId}/accept|update|reject|revoke
    // ===========================

    @TestFactory
    Stream<DynamicTest> acceptMandate() {
        return validator.as(DELEGATE)
                .apiCall(() -> apiClient.mandate().acceptMandateV1())
                .pathParams(() -> mandateIdParam(freshPendingMandate()))
                .targets(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, status(400), mandateIdTarget())
                .targets(List.of(FuzzScenario.REPLACED_WITH_NIL_UUID, FuzzScenario.REMOVED), status(404), mandateIdTarget())
                .payload(requestFactory::acceptRequest)
                // groups è facoltativo: la PF accetta senza gruppi
                .targets(
                        List.of(FuzzScenario.REMOVED, FuzzScenario.REPLACED_WITH_NULL),
                        success(),
                        List.<TargetExpression<BffAcceptRequest>>of(BffAcceptRequest::getGroups)
                )
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> updateMandate() {
        return validator.as(DELEGATE)
                .apiCall(() -> apiClient.mandate().updateMandateV1())
                .pathParams(() -> mandateIdParam(freshActiveMandate()))
                .targets(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, status(400), mandateIdTarget())
                .targets(List.of(FuzzScenario.REPLACED_WITH_NIL_UUID, FuzzScenario.REMOVED), status(404), mandateIdTarget())
                .payload(requestFactory::updateRequest)
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> rejectMandate() {
        return validator.as(DELEGATE)
                .apiCall(() -> apiClient.mandate().rejectMandateV1())
                .pathParams(() -> mandateIdParam(freshPendingMandate()))
                .targets(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, status(400), mandateIdTarget())
                .targets(List.of(FuzzScenario.REPLACED_WITH_NIL_UUID, FuzzScenario.REMOVED), status(404), mandateIdTarget())
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> revokeMandate() {
        return validator.as(DELEGATOR)
                .apiCall(() -> apiClient.mandate().revokeMandateV1())
                .pathParams(() -> mandateIdParam(freshActiveMandate()))
                .targets(FuzzScenario.REPLACED_WITH_MALFORMED_UUID, status(400), mandateIdTarget())
                .targets(List.of(FuzzScenario.REPLACED_WITH_NIL_UUID, FuzzScenario.REMOVED), status(404), mandateIdTarget())
                .tests();
    }

    // ===========================
    // Letture: /bff/v1/mandate/delegate, /delegate/count
    // ===========================

    @TestFactory
    Stream<DynamicTest> searchMandatesByDelegate() {
        return validator.as(DELEGATE)
                .apiCall(() -> apiClient.mandate().searchMandatesByDelegateV1())
                .payload(() -> requestFactory.searchRequest(delegator()))
                .queryParams(() -> Map.of("size", 10))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> countMandatesByDelegate() {
        return validator.as(DELEGATE)
                .apiCall(() -> apiClient.mandate().countMandatesByDelegateV1())
                .queryParams(() -> Map.of("status", "pending"))
                .tests();
    }

    @TestFactory
    Stream<DynamicTest> getMandatesByDelegate() {
        return validator.as(DELEGATOR)
                .apiCall(() -> apiClient.mandate().getMandatesByDelegateV1())
                .queryParams(() -> Map.of("status", "pending"))
                .tests();
    }

    // ===========================
    // Precondizioni
    // ===========================

    private UUID freshPendingMandate() {
        clearMandate();
        delegationUseCase.createDelegation(delegator(), delegate(), delegationRequestFactory.defaultCreation());
        return UUID.fromString(delegationUseCase.findDelegation(delegator(), delegate()).getMandateId());
    }

    private UUID freshActiveMandate() {
        clearMandate();
        delegationUseCase.createDelegation(delegator(), delegate(), delegationRequestFactory.defaultCreation());
        Delegation pending = delegationUseCase.findDelegation(delegator(), delegate());
        delegationUseCase.acceptDelegation(delegate(), pending, delegationRequestFactory.defaultCreation().verificationCode());
        return UUID.fromString(pending.getMandateId());
    }

    /** Revoca l'eventuale delega attiva o in attesa della coppia, lasciata da un caso precedente. */
    private void clearMandate() {
        if (delegationUseCase.hasDelegation(delegator(), delegate())) {
            delegationUseCase.revokeDelegation(delegator(), delegationUseCase.findDelegation(delegator(), delegate()));
        }
    }

    private User delegator() {
        return userProvider.resolve(DELEGATOR);
    }

    private User delegate() {
        return userProvider.resolve(DELEGATE);
    }

    // il tipo UUID abilita gli scenari REPLACED_WITH_MALFORMED_UUID / REPLACED_WITH_NIL_UUID
    private static Map<String, Object> mandateIdParam(UUID mandateId) {
        return Map.of(MANDATE_ID, mandateId);
    }

    private static List<TargetExpression<Map<String, Object>>> mandateIdTarget() {
        return List.of(params -> params.get(MANDATE_ID));
    }

    private static Consumer<Response> status(int statusCode) {
        return response -> response.then().statusCode(is(statusCode));
    }

    private static Consumer<Response> success() {
        return response -> response.then().statusCode(in(SUCCESS_STATUS_CODES));
    }
}
