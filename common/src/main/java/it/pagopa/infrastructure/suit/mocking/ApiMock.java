package it.pagopa.infrastructure.suit.mocking;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Selects a Java mock scenario for a JUnit test or factory. */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@ExtendWith(ApiMockExtension.class)
public @interface ApiMock {
    Class<? extends ApiMockScenario> value();
}
