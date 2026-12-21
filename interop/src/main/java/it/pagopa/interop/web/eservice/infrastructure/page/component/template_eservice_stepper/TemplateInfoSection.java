package it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;

@XPath(".//div[contains(@class, 'MuiPaper-root') and .//input[@id='name'] and .//textarea[@id='description']]")
public interface TemplateInfoSection extends Component {

    @XPath(".//h2")
    Label sectionTitle();

    @XPath(".//input[@id='name']")
    TextField nameInput();

    @XPath(".//textarea[@id='intendedTarget']")
    TextField intendedTargetInput();

    @XPath(".//textarea[@id='description']")
    TextField descriptionInput();
}

