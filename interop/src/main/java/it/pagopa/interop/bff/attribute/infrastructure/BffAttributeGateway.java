package it.pagopa.interop.bff.attribute.infrastructure;

import it.pagopa.application.context.EntityStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.eservice.infrastructure.BffEServiceDescriptorGateway;
import it.pagopa.interop.common.attribute.application.AttributeGateway;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.AttributeKind;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.kernel.domain.AttributeRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.AttributeSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.CreatedResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BffAttributeGateway implements AttributeGateway {

    private static final int PAGE_SIZE = 50;
    private final BffAttributeRestClient restClient;
    private final BffEServiceDescriptorGateway descriptorGateway;
    private final BffAttributeMapper mapper;

    @Override
    public Attribute getAttribute(AttributeRef attributeRef) {
        return restClient.getAttribute(attributeRef.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(mapper::toAttribute)
                .updateContext()
                .get();
    }

    @Override
    public Attribute getCertifiedAttributeByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attribute name is required");
        }
        UUID match = null;
        for (int offset = 0; ; offset += PAGE_SIZE) {
            var page = restClient.getCertifiedAttributesByName(name, offset, PAGE_SIZE)
                    .withPolling(PollingStrategy.UNTIL_SUCCESS)
                    .get();
            if (page == null || page.getPagination() == null || page.getPagination().getTotalCount() == null
                    || page.getPagination().getTotalCount() < 0 || page.getResults() == null
                    || page.getResults().size() > PAGE_SIZE) {
                throw new IllegalStateException("Invalid attribute search page for name: " + name);
            }
            for (var entry : page.getResults()) {
                if (entry == null || entry.getId() == null || entry.getName() == null || entry.getKind() == null) {
                    throw new IllegalStateException("Invalid attribute search result for name: " + name);
                }
                if (name.equals(entry.getName())
                        && entry.getKind() == it.pagopa.interop.generated.openapi.clients.bff.model.AttributeKind.CERTIFIED) {
                    if (match != null && !match.equals(entry.getId())) {
                        throw new IllegalStateException("Multiple certified attributes found with name: " + name);
                    }
                    match = entry.getId();
                }
            }
            if (offset + page.getResults().size() >= page.getPagination().getTotalCount()) break;
            if (page.getResults().size() != PAGE_SIZE) {
                throw new IllegalStateException("Incomplete attribute search page at offset " + offset + " for name: " + name);
            }
        }
        if (match == null) {
            throw new IllegalStateException("Certified attribute not found with name: " + name);
        }
        UUID attributeId = match;
        return restClient.getAttribute(attributeId)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(mapper::toAttribute)
                .map(attribute -> {
                    if (attribute == null || !attributeId.equals(attribute.getId())
                            || attribute.getKind() != AttributeKind.CERTIFIED || !name.equals(attribute.getName())) {
                        throw new IllegalStateException("Certified attribute changed during lookup: " + name);
                    }
                    return attribute;
                })
                .updateContext()
                .get();
    }

    @Override
    public Optional<Attribute> findAttributeByOriginAndCode(String origin, String code) {
        var result = restClient.getAttributeByOriginAndCode(origin, code)
                .withPolling(response -> response.isSuccess()
                        || response instanceof ApiResponse apiResponse && apiResponse.getStatusCode() == 404);
        if (result.getRaw() instanceof ApiResponse response && response.getStatusCode() == 404) {
            log.info("Attribute {}/{} is not present in the registry", origin, code);
            return Optional.empty();
        }
        return Optional.of(result.map(mapper::toAttribute).get());
    }

    @Override
    public Attribute createAttribute(Attribute attribute) {
        return creationRequest(attribute)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(resource -> getAttribute(new AttributeRef(resource.getId())))
                .updateContext()
                .get();
    }

    @Override
    public void removeCertifiedAttributeThreshold(EServiceRef eServiceRef, EServiceDescriptorRef eServiceDescriptorRef, EServiceDescriptorState state, int groupIndex, int attributeIndex) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void certifiedAttributeThresholdShouldBeRemoved() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public Attribute createCertifiedAttribute(Attribute attribute) {
        return createAttribute(attribute);
    }

    @Override
    public boolean supports(Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    @Override
    public void attemptAttributeCreation(Attribute attribute) {
        creationRequest(attribute).withoutPolling();
    }

    private TestChain<CreatedResource> creationRequest(Attribute attribute) {
        AttributeSeed seed = new AttributeSeed().name(attribute.getName()).description(attribute.getDescription());
        return switch (attribute.getKind()) {
            case CERTIFIED -> restClient.createCertifiedAttribute(seed);
            case DECLARED -> restClient.createDeclaredAttribute(seed);
            case VERIFIED -> restClient.createVerifiedAttribute(seed);
            case CERTIFIED_DISCRETE -> restClient.createCertifiedDiscreteAttribute(seed);
        };
    }
}
