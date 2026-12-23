package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

@XPath(".//div[contains(@class, 'MuiPaper-root') and .//h2[normalize-space()='Attributi']]")
public interface OrganizationRegistryAttributesSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2')][1]")
    Label sectionDescription();

    @XPath(".//section[.//h3[normalize-space()='Attributi Certificati']]")
    AttributeSubSection certifiedAttributesSection();

    @XPath(".//section[.//h3[normalize-space()='Attributi Verificati']]")
    AttributeSubSection verifiedAttributesSection();

    @XPath(".//section[.//h3[normalize-space()='Attributi Dichiarati']]")
    AttributeSubSection declaredAttributesSection();

    interface AttributeSubSection extends Component {

        @XPath(".//h3")
        Label title();

        @XPath(".//p[contains(@class, 'MuiTypography-body2')][1]")
        Label description();

        @XPath(".//p[contains(@class, 'MuiTypography-body2')][1]//a")
        Link descriptionLink();
    }
}
