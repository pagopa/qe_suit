package it.frontend.e2e.framework.core.adapter.decorator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AbstractAdapterLoggingDecoratorTest {

    @Test
    void passwordFieldTextIsMasked() {
        assertEquals(AbstractAdapterLoggingDecorator.MASKED_TEXT,
                AbstractAdapterLoggingDecorator.textForLog("//*[@id=\"Password\"]", "secret"));
        assertEquals(AbstractAdapterLoggingDecorator.MASKED_TEXT,
                AbstractAdapterLoggingDecorator.textForLog("//input[@type='password']", "secret"));
    }

    @Test
    void otherFieldTextIsLogged() {
        assertEquals("mario.rossi", AbstractAdapterLoggingDecorator.textForLog("//*[@id=\"Email\"]", "mario.rossi"));
    }

    @Test
    void nullTextIsKept() {
        assertNull(AbstractAdapterLoggingDecorator.textForLog("//*[@id=\"password\"]", null));
    }
}
