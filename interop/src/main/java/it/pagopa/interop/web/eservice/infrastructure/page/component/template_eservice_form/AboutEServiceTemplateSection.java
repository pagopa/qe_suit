package it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.mui.TextField;

@XPath(".//*[@id='name']/ancestor::*[contains(@class, 'MuiPaper-root')][1]")
public interface AboutEServiceTemplateSection extends Component {

    @XPath(".//h2")
    Label title();

    @XPath(".//*[@id='name']")
    TextField nameInput();

    @XPath(".//*[@id='name-infoLabel']")
    Label nameHelperText();

    @XPath(".//*[@id='intendedTarget']")
    TextField intendedTargetInput();

    @XPath(".//*[@id='description']")
    TextField descriptionInput();
}

