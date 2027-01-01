package it.pagopa.interop.common.attribute.application;

import it.pagopa.interop.common.eservice.domain.EService;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptor;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.attribute.domain.AttributeKind;
import it.pagopa.interop.common.kernel.domain.AttributeRef;
import it.pagopa.utils.RandomUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttributeUseCase {
    private final AttributeGateway attributeGateway;

    public Attribute getAttribute(AttributeRef attributeRef) {
        return attributeGateway.getAttribute(attributeRef);
    }

    public Attribute getCertifiedAttributeByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attribute name is required");
        }
        return attributeGateway.getCertifiedAttributeByName(name);
    }

    public Attribute createCertifiedAttribute() {
        String name = RandomUtils.randomAlphanumericName("certified-", 10);
        return createCertifiedAttribute("attribute-" + UUID.randomUUID() + "-CERTIFIED");
    }

    public Attribute createCertifiedAttribute(String name) {
        return createAttribute(AttributeKind.CERTIFIED, name);
    }

    public Attribute createAttribute(AttributeKind kind, String name) {
        return attributeGateway.createAttribute(creationAttribute(kind, name));
    }

    public void removeCertifiedAttributeThreshold(EService eService, int groupIndex, int attributeIndex) {
        EServiceDescriptor lastEServiceDescriptor = eService.getLatestDescriptor();
        attributeGateway.removeCertifiedAttributeThreshold(eService.getRef(), lastEServiceDescriptor.getRef(), lastEServiceDescriptor.getState(), groupIndex, attributeIndex);
    }

    public void certifiedAttributeThresholdRemoved() {
        attributeGateway.certifiedAttributeThresholdShouldBeRemoved();
    }

    public void attemptAttributeCreation(AttributeKind kind, String name) {
        attributeGateway.attemptAttributeCreation(creationAttribute(kind, name));
    }

    private Attribute creationAttribute(AttributeKind kind, String name) {
        java.util.Objects.requireNonNull(kind, "Attribute kind is required");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attribute name is required");
        }
        return Attribute.builder()
                .name(name)
                .description("Test Description")
                .kind(kind)
                .build();
    }
}
