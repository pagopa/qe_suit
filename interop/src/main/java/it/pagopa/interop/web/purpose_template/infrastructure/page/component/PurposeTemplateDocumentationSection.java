package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;

public interface PurposeTemplateDocumentationSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body') and not(normalize-space()='Documenti a supporto')]")
    Label sectionDescription();

    @XPath(".//p[normalize-space()='Documenti a supporto']")
    Label documentsLabel();

    @XPath(".//p[normalize-space()='Documenti a supporto']/ancestor::div[1]/following-sibling::div[1]")
    Label documentsValue();
}

