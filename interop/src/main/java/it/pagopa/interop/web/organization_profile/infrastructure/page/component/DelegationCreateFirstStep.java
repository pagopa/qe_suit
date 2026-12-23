package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

/** Primo step "Crea Delega": scelta del tipo di delega. */
public interface DelegationCreateFirstStep extends Component {

    @XPath(".//h2")
    Label title();

    @XPath(".//button[@role='radio' and contains(normalize-space(), 'delega all’erogazione')]")
    Button producerDelegationOption();

    default void selectProducerDelegation() {
        producerDelegationOption().click();
    }
}
