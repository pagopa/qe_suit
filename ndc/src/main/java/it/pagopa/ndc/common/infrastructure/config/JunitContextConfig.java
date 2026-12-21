package it.pagopa.ndc.common.infrastructure.config;

import org.springframework.boot.test.context.TestConfiguration;

/**
 * Contesto dei test JUnit puri (contract test). Il portale NDC è pubblico: non servono sessione utente,
 * canale né store di entità, quindi per ora non dichiara bean. Resta per avere lo stesso formato degli altri
 * moduli ({@code @SpringBootTest(classes = {TestBootApp, JunitContextConfig, WebJUnitSuitConfig})}).
 */
@TestConfiguration
public class JunitContextConfig {
}
