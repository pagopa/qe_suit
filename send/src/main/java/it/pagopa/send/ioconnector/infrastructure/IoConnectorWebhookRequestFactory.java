package it.pagopa.send.ioconnector.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Payload baseline del webhook di pn-io-connector: ogni richiesta e' valida per contratto, cosi' che un fallimento
 * sia sempre attribuibile alla mutazione applicata dal fuzzer. L'evento e' message.test, confermato dal consumer
 * senza effetti su pn-IOConnectorRequests. La spec non dichiara le proprieta' dell'evento
 * (additionalProperties: true): il client generato accetta List<Map<String, Object>>.
 */
@Component
public class IoConnectorWebhookRequestFactory {

    // TODO: serviceId di test con webhookEnabled=true e segreto caricato nel secret di pn-io-connector.
    @Value("${io-connector.webhook.service-id}")
    private String serviceId;

    public String serviceId() {
        return serviceId;
    }

    public List<Map<String, Object>> messageTestEvents() {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", "message.test");
        event.put("occurredAt", OffsetDateTime.now().toString());
        return new ArrayList<>(List.of(event));
    }
}