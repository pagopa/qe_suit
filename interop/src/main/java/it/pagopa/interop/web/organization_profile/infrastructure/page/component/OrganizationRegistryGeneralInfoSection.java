package it.pagopa.interop.web.organization_profile.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;

@XPath(".//section[.//h2[normalize-space()='Informazioni generali']]")
public interface OrganizationRegistryGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[normalize-space()='Data di adesione']")
    Label onboardingDateLabel();

    @XPath(".//p[normalize-space()='Codice IPA']")
    Label ipaCodeLabel();

    @XPath(".//div[contains(@class, 'MuiStack-root') and .//p[normalize-space()='Codice IPA'] and count(.//button) = 1]//button")
    Button ipaCodeCopyButton();

    @XPath(".//p[normalize-space()='ID ente']")
    Label tenantIdLabel();

    @XPath(".//div[contains(@class, 'MuiStack-root') and .//p[normalize-space()='ID ente'] and count(.//button) = 1]//button")
    Button tenantIdCopyButton();
}
