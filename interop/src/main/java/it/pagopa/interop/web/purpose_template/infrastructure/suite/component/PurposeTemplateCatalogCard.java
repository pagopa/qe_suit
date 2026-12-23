package it.pagopa.interop.web.purpose_template.infrastructure.suite.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

public interface PurposeTemplateCatalogCard extends Component {

    @XPath(".//div[contains(@class, 'MuiCardHeader-root')]")
    Label targetTenantKind();

    @XPath(".//div[contains(@class, 'MuiCardContent-root')]//h6")
    Label title();

    @XPath(".//div[contains(@class, 'MuiCardContent-root')]//p")
    Label description();

    @XPath(".//div[contains(@class, 'MuiCardActions-root')]//div[contains(@class, 'MuiAvatar-root')]")
    Component creatorAvatar();

    @XPath(".//div[contains(@class, 'MuiCardActions-root')]//*[contains(@class, 'MuiTypography-caption')]")
    Label creatorName();

    @XPath(".//div[contains(@class, 'MuiCardActions-root')]//a[normalize-space()='Visualizza']")
    Link inspectLink();
}

