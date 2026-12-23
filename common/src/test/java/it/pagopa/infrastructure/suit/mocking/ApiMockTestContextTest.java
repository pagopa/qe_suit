package it.pagopa.infrastructure.suit.mocking;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;
import it.frontend.e2e.framework.web.adapter.model.BrowserSettings;
import it.frontend.e2e.framework.web.mocking.MockConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApiMockTestContextTest {
    private static final Class<? extends ApiMockScenario> FIXTURE = FixtureMock.class;
    private static final String NAME = FIXTURE.getName();
    private static final BrowserSettings SETTINGS = BrowserSettings.defaults();

    public record CountDto(int count) {}

    public static final class FixtureMock implements ApiMockScenario {
        @Override public void configure(ApiMockBuilder mock) {
            ApiOperation items = () -> new OperationMetadata("getItems", "GET", "/items", List.of(),
                    List.of(new OperationMetadata.Response("200", "application/json",
                            OperationMetadata.PayloadType.json(CountDto.class), "{}")));
            mock.baseUrl("${fixture.origin}/api");
            mock.on(items).id("fixture").respondWith(new CountDto(1));
        }
    }

    public static final class ForbiddenOnlyMock implements ApiMockScenario {
        @Override public void configure(ApiMockBuilder mock) {
            ApiOperation delete = () -> new OperationMetadata("deleteItem", "DELETE", "/items/{id}",
                    List.of(), List.of());
            mock.baseUrl("${fixture.origin}/api");
            mock.on(delete).id("no-delete").mustNotBeCalled();
        }
    }

    @Test void forbiddenOnlyScenarioUsesNormalRunnerBindingAndBrowserCleanup() {
        var observed = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        try (var context = ApiMockTestContext.open(ForbiddenOnlyMock.class)) {
            assertSame(adapter, create("https://test.example.test", observed, adapter));
            assertTrue(observed.get().mocks().isEmpty());
            assertEquals("no-delete", observed.get().forbidden().get(0).id());
            assertEquals("test.example.test", observed.get().interceptionScopes().get(0).origin().host());
        }
        verify(adapter).close();
        assertFalse(ApiMockTestContext.isActive());
    }

    private static IWebPresentationApiAdapter create(String origin, AtomicReference<MockConfiguration> seen,
                                                     IWebPresentationApiAdapter adapter) {
        return ApiMockTestContext.createAdapter(SETTINGS, s -> s.replace("${fixture.origin}", origin), (s, cfg) -> {
            seen.set(cfg);
            return adapter;
        });
    }

    @Test void tagsSelectConfigAndClosingReleasesBrowserAndClearsThreadBinding() {
        var observed = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        assertNull(ApiMockTestContext.fromTags(List.of("@web")));
        try (var context = ApiMockTestContext.fromTags(List.of("@web", "@Mock(" + NAME + ")"))) {
            assertSame(adapter, create("https://test.example.test", observed, adapter));
            assertEquals("test.example.test", observed.get().scope().get(0).origin().host());
        }
        verify(adapter).close();
        create("https://test.example.test", observed, adapter);
        assertNull(observed.get());
    }

    @Test void rejectsMultipleMalformedOrUnusedMockDeclarations() {
        assertThrows(IllegalArgumentException.class, () -> ApiMockTestContext.fromTags(List.of("@Mock(a.A)", "@Mock(b.B)")));
        assertThrows(IllegalArgumentException.class, () -> ApiMockTestContext.fromTags(List.of("@Mock()")));
        assertThrows(IllegalArgumentException.class, () -> ApiMockTestContext.fromTags(List.of("@Mock(java.lang.String)")));
        assertThrows(IllegalArgumentException.class, () -> ApiMockTestContext.fromTags(List.of("@Mock(no.such.Scenario)")));
        var context = ApiMockTestContext.open(FIXTURE);
        assertThrows(AssertionError.class, context::close);
        var seen = new AtomicReference<MockConfiguration>();
        create("https://test.example.test", seen, mock(IWebPresentationApiAdapter.class));
        assertNull(seen.get());
    }

    @Test void closesAllBrowsersOnFailureAndDoesNotLeakContext() {
        var one = mock(IWebPresentationApiAdapter.class);
        var two = mock(IWebPresentationApiAdapter.class);
        doThrow(new AssertionError("unexpected request")).when(two).close();
        var seen = new AtomicReference<MockConfiguration>();
        var context = ApiMockTestContext.open(FIXTURE);
        create("https://test.example.test", seen, one);
        create("https://test.example.test", seen, two);
        assertThrows(AssertionError.class, context::close);
        verify(one).close(); verify(two).close();
        create("https://test.example.test", seen, one);
        assertNull(seen.get());
    }

    @Test void dynamicChildCanRunOverAnotherFactoryGuardWithoutSharingItsScenario() {
        var seen = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        // Model a ForkJoin worker waiting for factory A and executing a child of factory B.
        try (var guard = ApiMockTestContext.factory(FIXTURE)) {
            try (var child = ApiMockTestContext.dynamicChild(ForbiddenOnlyMock.class)) {
                assertSame(adapter, create("https://test.example.test", seen, adapter));
                assertTrue(seen.get().mocks().isEmpty());
                assertEquals("no-delete", seen.get().forbidden().get(0).id());
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.dynamicChild(FIXTURE));
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.open(FIXTURE));
            }
            verify(adapter).close();
            assertTrue(ApiMockTestContext.isActive());
            // The original guard is restored, not silently discarded or replaced by the child.
            assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));

            // A subsequent child of the original factory still receives its own configuration.
            var originalAdapter = mock(IWebPresentationApiAdapter.class);
            try (var child = ApiMockTestContext.dynamicChild(FIXTURE)) {
                assertSame(originalAdapter, create("https://uat.example.test", seen, originalAdapter));
                assertEquals("fixture", seen.get().mocks().get(0).id());
                assertEquals("uat.example.test", seen.get().scope().get(0).origin().host());
            }
            verify(originalAdapter).close();
        }
        assertFalse(ApiMockTestContext.isActive());
    }

    @Test void dynamicChildRestoresUnrelatedFactoryGuardEvenWhenBrowserCleanupFails() {
        var seen = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        doThrow(new AssertionError("unexpected request")).when(adapter).close();

        try (var guard = ApiMockTestContext.factory(FIXTURE)) {
            var child = ApiMockTestContext.dynamicChild(ForbiddenOnlyMock.class);
            create("https://test.example.test", seen, adapter);
            assertEquals("unexpected request", assertThrows(AssertionError.class, child::close).getMessage());
            verify(adapter).close();
            assertTrue(ApiMockTestContext.isActive());
            assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));
        }
        assertFalse(ApiMockTestContext.isActive());
    }

    @Test void nestedJupiterFactoryRestoresOuterGuardAndDoesNotShareScenario() {
        var seen = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        try (var outer = ApiMockTestContext.factory(FIXTURE)) {
            // A factory guard is suspendable, but still cannot own a browser.
            try (var inner = ApiMockTestContext.factory(ForbiddenOnlyMock.class)) {
                assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));
                assertThrows(IllegalStateException.class, outer::close);
                try (var child = ApiMockTestContext.dynamicChild(ForbiddenOnlyMock.class)) {
                    assertSame(adapter, create("https://test.example.test", seen, adapter));
                    assertEquals("no-delete", seen.get().forbidden().get(0).id());
                    assertThrows(IllegalStateException.class, () -> ApiMockTestContext.factory(FIXTURE));
                    assertThrows(IllegalStateException.class, () -> ApiMockTestContext.junitTest(FIXTURE));
                }
                verify(adapter).close();
                assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));
            }
            assertTrue(ApiMockTestContext.isActive());
            assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));
            var original = mock(IWebPresentationApiAdapter.class);
            try (var child = ApiMockTestContext.dynamicChild(FIXTURE)) {
                assertSame(original, create("https://uat.example.test", seen, original));
                assertEquals("fixture", seen.get().mocks().get(0).id());
            }
            verify(original).close();
        }
        assertFalse(ApiMockTestContext.isActive());
    }

    @Test void regularJupiterTestRestoresFactoryGuardEvenOnCleanupFailureAndManualOpensRemainStrict() {
        var seen = new AtomicReference<MockConfiguration>();
        var adapter = mock(IWebPresentationApiAdapter.class);
        doThrow(new AssertionError("unexpected request")).when(adapter).close();
        try (var outer = ApiMockTestContext.factory(FIXTURE)) {
            // Only extension-managed scopes may suspend a factory guard.
            assertThrows(IllegalStateException.class, () -> ApiMockTestContext.open(ForbiddenOnlyMock.class));
            assertThrows(IllegalStateException.class, () -> ApiMockTestContext.fromTags(List.of("@Mock(" + NAME + ")")));
            try (var test = ApiMockTestContext.junitTest(ForbiddenOnlyMock.class)) {
                assertSame(adapter, create("https://test.example.test", seen, adapter));
                assertEquals("no-delete", seen.get().forbidden().get(0).id());
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.junitTest(FIXTURE));
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.factory(FIXTURE));
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.dynamicChild(FIXTURE));
                assertThrows(IllegalStateException.class, () -> ApiMockTestContext.open(FIXTURE));
                assertEquals("unexpected request", assertThrows(AssertionError.class, test::close).getMessage());
            }
            verify(adapter).close();
            assertTrue(ApiMockTestContext.isActive());
            assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));

            // A regular mocked test that never used a browser must still fail the quality gate.
            try (var unused = ApiMockTestContext.junitTest(ForbiddenOnlyMock.class)) {
                assertThrows(AssertionError.class, unused::close);
            }
            assertTrue(ApiMockTestContext.isActive());
            assertThrows(IllegalStateException.class, () -> create("https://test.example.test", seen, adapter));
        }
        assertFalse(ApiMockTestContext.isActive());
    }

    @Test void parallelRunnerThreadsResolveTheirOwnEnvironmentAndDoNotShareState() throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        try {
            var a = executor.submit(() -> execute("https://test.example.test"));
            var b = executor.submit(() -> execute("https://uat.example.test"));
            assertEquals("test.example.test", a.get(5, TimeUnit.SECONDS));
            assertEquals("uat.example.test", b.get(5, TimeUnit.SECONDS));
        } finally { executor.shutdownNow(); }
    }

    private static String execute(String origin) {
        var seen = new AtomicReference<MockConfiguration>();
        try (var context = ApiMockTestContext.open(FIXTURE)) {
            create(origin, seen, mock(IWebPresentationApiAdapter.class));
            return seen.get().scope().get(0).origin().host();
        }
    }
}
