package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

@XPath(".//section[.//h2[normalize-space()='Contatti']]")
public interface OrganizationRegistryContactsSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//button[normalize-space()='Modifica']")
    Button editButton();

    @XPath(".//p[normalize-space()='Indirizzo email']")
    Label emailLabel();

    @XPath(".//p[normalize-space()='Ricezione mail di cortesia']")
    Label courtesyEmailNotificationLabel();

    @XPath(".//p[normalize-space()='Note']")
    Label notesLabel();
}
