package it.pagopa.infrastructure.suit.mocking;

/** A fresh, independent scenario is constructed for each test execution. */
@FunctionalInterface
public interface ApiMockScenario {
    void configure(ApiMockBuilder mock);
}
