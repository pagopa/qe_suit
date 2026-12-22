package it.frontend.e2e.framework.web.mocking.transport;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.PathPattern;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.BeforeRequestSent;
import org.openqa.selenium.bidi.network.RequestData;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static it.frontend.e2e.framework.web.mocking.MockConfiguration.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BiDiNetworkMockingLifecycleTest {
    private static final String BASE = "https://example.test";
    private static final Origin ORIGIN = Origin.parse(BASE);
    private static final String INTERCEPT = "intercept-1";

    @Test void forbiddenAndUnexpectedEventsDeliveredDuringQuitStillFailTheQualityGate() {
        var network = network();
        var transport = new BiDiNetworkMocking(configuration(false), network);
        var listener = listener(network);
        var failure = assertThrows(AssertionError.class, () -> transport.closeSession(() -> {
            assertTrue(transport.isClosing());
            listener.accept(event("DELETE", "/item", INTERCEPT));
            listener.accept(event("GET", "/items/unknown", INTERCEPT));
            // Valid requests arriving during quit remain suspended, not delivered or released.
            listener.accept(event("GET", "/items/known", INTERCEPT));
            listener.accept(event("GET", "/real", INTERCEPT));
        }));
        assertTrue(failure.getMessage().contains("FORBIDDEN"));
        assertTrue(failure.getMessage().contains("no-delete"));
        assertTrue(failure.getMessage().contains("UNEXPECTED"));
        assertFalse(failure.getMessage().contains("TRANSPORT_ERROR"));
        verify(network, never()).continueRequest(any());
        verify(network, never()).provideResponse(any());
        verify(network, never()).failRequest(anyString());
        assertThrows(AssertionError.class, transport::verifyClosed);
    }

    @Test void aLateMatchingRequestDoesNotSatisfyARequiredMockWithoutBrowserAcknowledgement() {
        var network = network();
        var transport = new BiDiNetworkMocking(configuration(true), network);
        var listener = listener(network);
        var failure = assertThrows(AssertionError.class, () -> transport.closeSession(() ->
                listener.accept(event("GET", "/items/known", INTERCEPT))));
        assertTrue(failure.getMessage().contains("missing required mocks=[known-item]"));
        verify(network, never()).provideResponse(any());
    }

    @Test void ignoresEventsFromOtherInterceptionsAndSealsAuditAfterQuit() {
        var network = network();
        var transport = new BiDiNetworkMocking(configuration(false), network);
        var listener = listener(network);
        assertDoesNotThrow(() -> transport.closeSession(() ->
                listener.accept(event("DELETE", "/item", "other-intercept"))));
        listener.accept(event("DELETE", "/item", INTERCEPT));
        assertDoesNotThrow(transport::verifyClosed);
        verify(network, never()).failRequest(anyString());
    }

    @Test void drainsInFlightCommandsWithoutBlockingAuditOrIssuingNewCommands() throws Exception {
        var network = network();
        var commandStarted = new CountDownLatch(1);
        var releaseCommand = new CountDownLatch(1);
        var quitStarted = new CountDownLatch(1);
        doAnswer(invocation -> {
            commandStarted.countDown();
            if (!releaseCommand.await(10, TimeUnit.SECONDS)) throw new AssertionError("command not released");
            return null;
        }).when(network).provideResponse(any());
        var transport = new BiDiNetworkMocking(configuration(true), network);
        var listener = listener(network);
        var failure = new AtomicReference<Throwable>();
        Thread closer = new Thread(() -> {
            try {
                transport.closeSession(quitStarted::countDown);
            } catch (Throwable t) {
                failure.set(t);
            }
        }, "test-mock-session-close");
        closer.setDaemon(true);
        try {
            listener.accept(event("GET", "/items/known", INTERCEPT));
            assertTrue(commandStarted.await(2, TimeUnit.SECONDS));
            closer.start();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (!transport.isClosing() && System.nanoTime() < deadline) Thread.sleep(1);
            assertTrue(transport.isClosing());
            assertEquals(1L, quitStarted.getCount(), "quit must wait for the in-flight response");
            listener.accept(event("DELETE", "/item", INTERCEPT));
            releaseCommand.countDown();
            closer.join(3000);
            assertFalse(closer.isAlive(), "close must not deadlock");
            assertEquals(0L, quitStarted.getCount());
            var verification = assertInstanceOf(AssertionError.class, failure.get());
            assertTrue(verification.getMessage().contains("FORBIDDEN"));
            assertTrue(verification.getMessage().contains("missing required mocks=[]"));
            assertFalse(verification.getMessage().contains("TRANSPORT_ERROR"));
            verify(network, times(1)).provideResponse(any());
            verify(network, never()).failRequest(anyString());
        } finally {
            releaseCommand.countDown();
            if (closer.getState() == Thread.State.NEW) {
                try { transport.closeSession(() -> {}); } catch (AssertionError ignored) { }
            } else {
                closer.join(6000);
            }
        }
    }

    private static Network network() {
        var network = mock(Network.class);
        when(network.addIntercept(any())).thenReturn(INTERCEPT);
        return network;
    }

    private static MockConfiguration configuration(boolean required) {
        var scope = new Scope(ORIGIN, "GET", PathPattern.template("/items/{id}", Map.of()));
        var response = new Response(200, Map.of(), new byte[0], 0, false);
        var rule = new Rule("known-item", new Request("GET", ORIGIN, "/items/known", Map.of()), response, required);
        var forbidden = new ForbiddenRule("no-delete", new Request("DELETE", ORIGIN, "/item", Map.of()));
        return new MockConfiguration(List.of(scope), List.of(), List.of(rule), Map.of(), List.of(forbidden));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Consumer<BeforeRequestSent> listener(Network network) {
        ArgumentCaptor<Consumer<BeforeRequestSent>> captor = ArgumentCaptor.forClass((Class) Consumer.class);
        verify(network).onBeforeRequestSent(captor.capture());
        return captor.getValue();
    }

    private static BeforeRequestSent event(String method, String path, String intercept) {
        var request = mock(RequestData.class);
        when(request.getRequestId()).thenReturn("request-" + method + path);
        when(request.getMethod()).thenReturn(method);
        when(request.getUrl()).thenReturn(BASE + path);
        var event = mock(BeforeRequestSent.class);
        when(event.isBlocked()).thenReturn(true);
        when(event.getIntercepts()).thenReturn(List.of(intercept));
        when(event.getRequest()).thenReturn(request);
        return event;
    }
}
