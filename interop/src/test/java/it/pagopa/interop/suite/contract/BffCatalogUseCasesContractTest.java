package it.pagopa.interop.suite.contract;

import io.restassured.response.Response;
import it.pagopa.interop.TestBootApp;
import it.pagopa.interop.bff.infrastructure.config.BffApiContractConfig;
import it.pagopa.interop.common.infrastructure.config.JunitContextConfig;
import it.pagopa.interop.common.infrastructure.config.JunitEnvironmentProfiles;
import it.pagopa.interop.common.infrastructure.contract.InteropHttpContractValidator;
import it.pagopa.interop.common.kernel.context.AuthSession;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.generated.openapi.clients.bff.ApiClient;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogUseCase;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static it.pagopa.interop.bff.infrastructure.config.BffApiContractConfig.DEFAULT_SUCCESS_STATUS_CODE;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Contract test BFF di GET /catalog/use-cases (casi d'uso del catalogo privato).
 */
@ActiveProfiles(resolver = JunitEnvironmentProfiles.class)
@SpringBootTest(classes = {TestBootApp.class, JunitContextConfig.class, BffApiContractConfig.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class BffCatalogUseCasesContractTest {

    private final ApiClient apiClient;
    private final InteropHttpContractValidator httpContractValidator;
    private final AuthSession authSession;

    public BffCatalogUseCasesContractTest(ApiClient apiClient,
            @Qualifier("bffInteropHttpContractValidator") InteropHttpContractValidator httpContractValidator,
            @Qualifier("userAuthSession") AuthSession authSession) {
        this.apiClient = apiClient;
        this.httpContractValidator = httpContractValidator;
        this.authSession = authSession;
    }

    /**
     * GET /catalog/use-cases non ha payload, path o query param: il fuzzing si limita al caso base del validator
     * e alle varianti dell'header Accept-Language, che per contratto ricade sull'italiano.
     */
    @Tag("private-catalog")
    @Tag("private-catalog-2")
    @TestFactory
    Stream<DynamicTest> getCatalogUseCases() {
        Stream<DynamicTest> baseline = httpContractValidator
                .as(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN)
                .apiCall(() -> apiClient.eservices().getCatalogUseCases())
                .tests();

        Stream<DynamicTest> acceptLanguage = Stream.of("it", "en", "it-IT,it;q=0.9,en;q=0.8", "xx", "", "*")
                .map(language -> dynamicTest(
                        "[Accept-Language] '" + language + "'",
                        () -> {
                            List<CatalogUseCase> useCases = callGetCatalogUseCases(language)
                                    .then().statusCode(is(DEFAULT_SUCCESS_STATUS_CODE))
                                    .extract().as(new io.restassured.common.mapper.TypeRef<List<CatalogUseCase>>() {});
                            Assertions.assertThat(useCases).as("Casi d'uso del catalogo").isNotEmpty();
                            Assertions.assertThat(useCases).allSatisfy(useCase -> {
                                Assertions.assertThat(useCase.getName()).isNotBlank();
                                Assertions.assertThat(useCase.getSlug()).isNotBlank();
                                Assertions.assertThat(useCase.getFieldId()).isNotNull();
                                Assertions.assertThat(useCase.getSubscribedEservices()).isNotNull();
                                Assertions.assertThat(useCase.getUnsubscribedEservices()).isNotNull();
                            });
                        }
                ));

        return Stream.concat(baseline, acceptLanguage);
    }

    private Response callGetCatalogUseCases(String acceptLanguage) {
        authSession.set(User.getTenantUser(Tenant.COMUNE_DI_MILANO, UserRole.ADMIN), Tenant.COMUNE_DI_MILANO);
        return apiClient.eservices().getCatalogUseCases()
                .reqSpec(reqSpec -> reqSpec.addHeader("Accept-Language", acceptLanguage))
                .execute(Function.identity());
    }
}
