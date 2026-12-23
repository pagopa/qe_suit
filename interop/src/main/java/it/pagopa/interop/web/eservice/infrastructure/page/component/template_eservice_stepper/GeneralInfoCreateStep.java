package it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_stepper;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.interop.web.eservice.infrastructure.page.component.template_eservice_form.EServiceDetailsSection;

@XPath(".//form")
public interface GeneralInfoCreateStep extends Component {

    TemplateInfoSection templateInfoSection();

    EServiceDetailsSection eServiceDetailsSection();

    SignalHubCreateSection signalHubSection();

    @XPath(".//button[@type='submit']")
    Button saveDraftButton();
}

