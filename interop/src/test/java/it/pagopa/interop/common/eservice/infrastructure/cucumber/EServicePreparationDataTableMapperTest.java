package it.pagopa.interop.common.eservice.infrastructure.cucumber;

import it.pagopa.interop.common.eservice.infrastructure.cucumber.dto.EServicePreparationConfiguration;
import it.pagopa.interop.common.infrastructure.cucumber.DataTableMapper;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.dto.ConfigurableText;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EServicePreparationDataTableMapperTest {
    private static final ValidatorFactory VALIDATORS = Validation.buildDefaultValidatorFactory();
    private final DataTableMapper mapper = new DataTableMapper(VALIDATORS.getValidator());

    @AfterEach
    void clearGherkinKeys() {
        DataTableMapper.clearGherkinKeys();
    }

    @AfterAll
    static void close() {
        VALIDATORS.close();
    }

    @Test
    void mapsCamelCaseHeadersReceivedFromCucumber() {
        var configuration = transform(Map.of(
                "alias", "ES-1",
                "erogatore", "Comune di Milano",
                "nome", "Dashboard Archiviazione Intera",
                "chiamateGiornaliereTotali", "1000",
                "chiamateGiornalierePerFruitore", "250",
                "approvazioneRichiesteDiFruizione", "automatica"));

        assertThat(configuration.getAlias()).isEqualTo("ES-1");
        assertThat(configuration.getProducer()).isEqualTo(Tenant.COMUNE_DI_MILANO);
        assertThat(configuration.getName()).isEqualTo(ConfigurableText.random("Dashboard Archiviazione Intera"));
        assertThat(configuration.getDailyCallsTotal()).isEqualTo(1000);
        assertThat(configuration.getDailyCallsPerConsumer()).isEqualTo(250);
        assertThat(configuration.getApprovalPolicy()).isEqualTo("automatica");
    }

    @Test
    void retainsCompatibilityWithOriginalHeaders() {
        var configuration = transform(Map.of(
                "erogatore", "Comune di Milano",
                "chiamate giornaliere totali", "1200",
                "chiamate giornaliere per fruitore", "300",
                "approvazione richieste di fruizione", "manuale"));

        assertThat(configuration.getDailyCallsTotal()).isEqualTo(1200);
        assertThat(configuration.getDailyCallsPerConsumer()).isEqualTo(300);
        assertThat(configuration.getApprovalPolicy()).isEqualTo("manuale");
    }

    @Test
    void leavesOptionalConfigurationUnsetWhenOmitted() {
        var configuration = transform(Map.of("erogatore", "Comune di Milano"));

        assertThat(configuration.getDailyCallsTotal()).isNull();
        assertThat(configuration.getDailyCallsPerConsumer()).isNull();
        assertThat(configuration.getApprovalPolicy()).isNull();
    }

    @Test
    void stillValidatesPositiveQuotas() {
        assertThatThrownBy(() -> transform(Map.of(
                "erogatore", "Comune di Milano",
                "chiamateGiornalierePerFruitore", "0")))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("dailyCallsPerConsumer");
    }

    @Test
    void stillRejectsUnknownHeaders() {
        assertThatThrownBy(() -> transform(Map.of(
                "erogatore", "Comune di Milano",
                "chiamateGiornalierePerFruitorre", "250")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("chiamateGiornalierePerFruitorre");
    }

    private EServicePreparationConfiguration transform(Map<String, String> row) {
        return (EServicePreparationConfiguration) mapper.transform(row, EServicePreparationConfiguration.class);
    }
}
