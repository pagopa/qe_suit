package it.pagopa.interop.web.eservice.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;

@XPath(".//section[.//h2]")
public interface ProducerKeychainPublicKeyDetailsGeneralInfoSection extends Component {
    @XPath(".//h2")
    Label heading();

    @XPath(".//p[./span]/ancestor::*[.//p[not(./span)] and count(.//p[./span]) = 1][1]")
    List<InformationRow> rows();

    @XPath(".//button")
    Button buttons();

    @XPath(".//a")
    Link documentationLink();

    @XPath(".//*[self::input or self::textarea or @contenteditable='true']")
    Component editableFields();

    interface InformationRow extends Component {
        @XPath(".//p[not(./span)]")
        Label label();

        @XPath(".//p[./span]/span")
        Label value();

        @XPath(".//button")
        Button action();
    }
}
