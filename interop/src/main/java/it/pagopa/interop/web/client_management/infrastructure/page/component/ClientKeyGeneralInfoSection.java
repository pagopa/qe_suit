package it.pagopa.interop.web.client_management.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.domain.Component;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.infrastructure.suit.component.base.Link;

import java.util.List;
import java.util.Optional;

@XPath(".//section[.//h2]")
public interface ClientKeyGeneralInfoSection extends Component {

    @XPath(".//h2")
    Label heading();

    @XPath(".//div[contains(@class, 'MuiStack-root') and .//p[not(./span)] and count(.//p[./span]) = 1]")
    List<InformationRow> rows();

    @XPath(".//a")
    Link documentationLink();

    default Optional<InformationRow> findRowByLabel(String expectedLabel) {
        return rows().stream()
                .filter(row -> expectedLabel.equals(row.label().read().trim()))
                .findFirst();
    }

    interface InformationRow extends Component {

        @XPath(".//p[not(./span)]")
        Label label();

        @XPath(".//p/span")
        Label value();

        @XPath(".//button")
        Button copyButton();
    }
}
