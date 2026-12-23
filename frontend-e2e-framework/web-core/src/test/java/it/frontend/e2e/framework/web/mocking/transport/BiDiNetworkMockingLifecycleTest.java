package it.frontend.e2e.framework.web.mocking.transport;

import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import it.frontend.e2e.framework.web.mocking.PathPattern;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.bidi.BiDiException;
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

    @Test void canceledOutOfScopeRequestDoesNotInvalidateAnAcknowledgedRequiredNetworkError() throws Exception {
        var network = network();
        var continued = new CountDownLatch(1);
        var mocked = new CountDownLatch(1);
        doAnswer(invocation -> {
            continued.countDown();
            throw protocolFailure("no such request", "Request was canceled during navigation");
        }).when(network).continueRequest(any());
        doAnswer(invocation -> {
            mocked.countDown();
            return null;
        }).when(network).failRequest("request-GET/items/known");
        var scope = new Scope(ORIGIN, "GET", PathPattern.template("/items/{id}", Map.of()));
        var response = new Response(200, Map.of(), new byte[0], 0, true);
        var rule = new Rule("known-item", new Request("GET", ORIGIN, "/items/known", Map.of()), response, true);
        var transport = new BiDiNetworkMocking(new MockConfiguration(List.of(scope), List.of(),
                List.of(rule), Map.of()), network);
        try {
            var listener = listener(network);
            listener.accept(event("GET", "/ui/asset.js", INTERCEPT));
            listener.accept(event("GET", "/items/known", INTERCEPT));
            assertTrue(continued.await(5, TimeUnit.SECONDS));
            assertTrue(mocked.await(5, TimeUnit.SECONDS));
            assertDoesNotThrow(() -> transport.closeSession(() -> {}));
            assertDoesNotThrow(transport::verifyClosed);
            verify(network).continueRequest(any());
            verify(network).failRequest("request-GET/items/known");
            verify(network, never()).failRequest("request-GET/ui/asset.js");
            verify(network, never()).provideResponse(any());
        } finally {
            closeIfNeeded(transport);
        }
    }

    @Test void sameProtocolErrorOnRequiredMockRemainsFatalEvenWithAnotherSuccessfulDelivery() throws Exception {
        var network = network();
        var first = new CountDownLatch(1);
        var second = new CountDownLatch(1);
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        doAnswer(invocation -> {
            if (calls.incrementAndGet() == 1) {
                first.countDown();
                return null;
            }
            second.countDown();
            throw protocolFailure("no such request", "Controlled request no longer blocked");
        }).when(network).provideResponse(any());
        var transport = new BiDiNetworkMocking(configuration(true), network);
        try {
            var listener = listener(network);
            listener.accept(event("GET", "/items/known", INTERCEPT, "first-controlled-request"));
            assertTrue(first.await(5, TimeUnit.SECONDS));
            listener.accept(event("GET", "/items/known", INTERCEPT, "second-controlled-request"));
            assertTrue(second.await(5, TimeUnit.SECONDS));
            var failure = assertThrows(AssertionError.class, () -> transport.closeSession(() -> {}));
            assertTrue(failure.getMessage().contains("TRANSPORT_ERROR"));
            assertTrue(failure.getMessage().contains("ruleId=known-item"));
            assertTrue(failure.getMessage().contains("missing required mocks=[]"));
            verify(network, never()).continueRequest(any());
            verify(network).failRequest("second-controlled-request");
        } finally {
            closeIfNeeded(transport);
        }
    }

    @Test void missingRequiredMockIsNotSatisfiedByNoSuchRequest() throws Exception {
        var network = network();
        var failed = new CountDownLatch(1);
        doAnswer(invocation -> {
            failed.countDown();
            throw protocolFailure("no such request", "Controlled request no longer blocked");
        }).when(network).provideResponse(any());
        var transport = new BiDiNetworkMocking(configuration(true), network);
        try {
            listener(network).accept(event("GET", "/items/known", INTERCEPT));
            assertTrue(failed.await(5, TimeUnit.SECONDS));
            var failure = assertThrows(AssertionError.class, () -> transport.closeSession(() -> {}));
            assertTrue(failure.getMessage().contains("TRANSPORT_ERROR"));
            assertTrue(failure.getMessage().contains("missing required mocks=[known-item]"));
            verify(network, never()).continueRequest(any());
        } finally {
            closeIfNeeded(transport);
        }
    }

    @Test void explicitPassThroughStillFailsOnNoSuchRequest() throws Exception {
        var base = configuration(false);
        var config = new MockConfiguration(base.scope(),
                List.of(new Request("GET", ORIGIN, "/real", Map.of())), base.mocks(), base.onRefresh(), base.forbidden());
        assertFatalContinue(config, protocolFailure("no such request", "Request was canceled"));
    }

    @Test void unrelatedTransportErrorsAreNotIgnoredEvenIfMessageContainsNoSuchRequest() throws Exception {
        assertFatalContinue(configuration(false), protocolFailure("unknown error", "Diagnostic says no such request"));
        assertFatalContinue(configuration(false), new BiDiException("no such request"));
        assertFatalContinue(configuration(false), new org.openqa.selenium.TimeoutException("Command timeout"));
    }

    private static void assertFatalContinue(MockConfiguration config, RuntimeException error) throws Exception {
        var network = network();
        var failed = new CountDownLatch(1);
        doAnswer(invocation -> {
            failed.countDown();
            throw error;
        }).when(network).continueRequest(any());
        var transport = new BiDiNetworkMocking(config, network);
        try {
            listener(network).accept(event("GET", "/real", INTERCEPT));
            assertTrue(failed.await(5, TimeUnit.SECONDS));
            var failure = assertThrows(AssertionError.class, () -> transport.closeSession(() -> {}));
            assertTrue(failure.getMessage().contains("TRANSPORT_ERROR"));
            verify(network).failRequest("request-GET/real");
        } finally {
            closeIfNeeded(transport);
        }
    }

    private static BiDiException protocolFailure(String code, String message) {
        // Match Selenium 4.44 Connection.handleResponse / sendAndWait wrapping.
        return new BiDiException(new WebDriverException(
                "{\"type\":\"error\",\"id\":1,\"error\":\"" + code + "\",\"message\":\"" + message + "\"}"));
    }

    private static void closeIfNeeded(BiDiNetworkMocking transport) {
        if (!transport.isClosing()) {
            try { transport.closeSession(() -> {}); }
            catch (AssertionError ignored) { /* preserve the test's original failure */ }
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
        return event(method, path, intercept, "request-" + method + path);
    }

    private static BeforeRequestSent event(String method, String path, String intercept, String requestId) {
        var request = mock(RequestData.class);
        when(request.getRequestId()).thenReturn(requestId);
        when(request.getMethod()).thenReturn(method);
        when(request.getUrl()).thenReturn(BASE + path);
        var event = mock(BeforeRequestSent.class);
        when(event.isBlocked()).thenReturn(true);
        when(event.getIntercepts()).thenReturn(List.of(intercept));
        when(event.getRequest()).thenReturn(request);
        return event;
    }
}
