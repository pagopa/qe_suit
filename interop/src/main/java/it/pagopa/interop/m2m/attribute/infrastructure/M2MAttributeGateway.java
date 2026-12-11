package it.pagopa.interop.m2m.attribute.infrastructure;

import it.pagopa.interop.common.attribute.application.AttributeGateway;
import it.pagopa.interop.common.attribute.domain.Attribute;
import it.pagopa.interop.common.eservice.domain.EServiceDescriptorState;
import it.pagopa.interop.common.kernel.domain.AttributeRef;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.EServiceDescriptorRef;
import it.pagopa.interop.common.kernel.domain.EServiceRef;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class M2MAttributeGateway implements AttributeGateway {
    private UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("Attribute operations are not supported on M2M");
    }

    @Override
    public Attribute getAttribute(AttributeRef attributeRef) {
        throw unsupported();
    }

    @Override
    public Attribute getCertifiedAttributeByName(String name) {
        throw unsupported();
    }

    @Override
    public Optional<Attribute> findAttributeByOriginAndCode(String origin, String code) {
        throw unsupported();
    }

    @Override
    public Attribute createAttribute(Attribute attribute) {
        throw unsupported();
    }

    @Override
    public void removeCertifiedAttributeThreshold(EServiceRef eServiceRef, EServiceDescriptorRef descriptorRef,
                                                   EServiceDescriptorState state, int groupIndex, int attributeIndex) {
        throw unsupported();
    }

    @Override
    public void certifiedAttributeThresholdShouldBeRemoved() {
        throw unsupported();
    }

    @Override
    public Attribute createCertifiedAttribute(Attribute attribute) {
        throw unsupported();
    }

    @Override
    public void attemptAttributeCreation(Attribute attribute) {
        throw unsupported();
    }

    @Override
    public boolean supports(Channel channel) {
        return channel == Channel.M2M_V3;
    }
}
