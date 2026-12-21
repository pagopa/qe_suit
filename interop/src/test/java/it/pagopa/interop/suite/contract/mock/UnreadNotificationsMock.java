package it.pagopa.interop.suite.contract.mock;

import it.pagopa.infrastructure.suit.mocking.ApiMockBuilder;
import it.pagopa.infrastructure.suit.mocking.ApiMockScenario;
import it.pagopa.interop.generated.openapi.clients.bff.model.NotificationsCountBySection;
import it.pagopa.interop.generated.openapi.clients.bff.model.NotificationsCountBySectionCatalogoEService;

import static it.pagopa.interop.generated.openapi.clients.bff.api.BffOperation.GET_NOTIFICATIONS_COUNT_BY_SECTION;

/** Makes the side navigation show a badge on the Notifications entry, independently from the real QA data. */
public class UnreadNotificationsMock implements ApiMockScenario {

    @Override
    public void configure(ApiMockBuilder mock) {
        mock.baseUrl("${interop.web.mock.bff-base-url:${interop.api.base-url.bff}}");
        mock.on(GET_NOTIFICATIONS_COUNT_BY_SECTION).id("unread-notifications-count")
                .respondWith(new NotificationsCountBySection()
                        .notifiche(new NotificationsCountBySectionCatalogoEService().totalCount(3)))
                .mustBeCalled();
    }
}
