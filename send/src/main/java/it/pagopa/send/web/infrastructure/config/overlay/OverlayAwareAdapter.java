package it.pagopa.send.web.infrastructure.config.overlay;

import it.frontend.e2e.framework.web.adapter.IWebPresentationApiAdapter;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Set;

/**
 * Adapter del browser che chiude gli overlay prima delle interazioni. Prima di un clic o di una scrittura chiede a
 * ogni {@link OverlayHandler} se il suo overlay copre la pagina e, se sì, lo fa chiudere; poi esegue l'azione. Se
 * l'azione fallisce comunque per un overlay, lo chiude e la ripete una volta. Ricerche, letture e navigazione passano
 * senza controlli.
 * <p>
 * Il meccanismo non dipende dal progetto: i gestori dei singoli overlay si passano a {@link #wrap}.
 */
public final class OverlayAwareAdapter {

    private static final Set<String> INTERACTIONS = Set.of(
            "click", "clickAndAssert", "sendText", "sendTextAndAssert", "sendFile",
            "clear", "clearAndAssert", "clearAndSendText", "clearAndSendTextAndAssert");

    private OverlayAwareAdapter() {
    }

    public static IWebPresentationApiAdapter wrap(IWebPresentationApiAdapter adapter, OverlayHandler... handlers) {
        List<OverlayHandler> overlays = List.of(handlers);
        return (IWebPresentationApiAdapter) Proxy.newProxyInstance(
                IWebPresentationApiAdapter.class.getClassLoader(),
                new Class<?>[]{IWebPresentationApiAdapter.class},
                (proxy, method, args) -> invoke(adapter, overlays, method, args));
    }

    private static Object invoke(IWebPresentationApiAdapter adapter, List<OverlayHandler> overlays,
                                 Method method, Object[] args) throws Throwable {
        if (!INTERACTIONS.contains(method.getName())) {
            return call(adapter, method, args);
        }
        dismissBlocking(adapter, overlays);
        try {
            return call(adapter, method, args);
        } catch (RuntimeException e) {
            if (overlays.stream().noneMatch(overlay -> overlay.intercepted(e))) {
                throw e;
            }
            dismissBlocking(adapter, overlays);
            return call(adapter, method, args);
        }
    }

    // i gestori usano l'adapter originale: le loro interazioni non ripassano dai controlli
    private static void dismissBlocking(IWebPresentationApiAdapter adapter, List<OverlayHandler> overlays) {
        overlays.stream()
                .filter(overlay -> overlay.isBlocking(adapter))
                .forEach(overlay -> overlay.dismiss(adapter));
    }

    private static Object call(IWebPresentationApiAdapter adapter, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(adapter, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
