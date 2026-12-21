package it.pagopa.infrastructure.suit.component.mui;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.web.capability.core.Readable;
import it.frontend.e2e.framework.web.domain.Component;

@XPath(".//*[contains(@class, 'MuiTableCell-root')]")
public interface TableCell extends Component, Readable<String> {
}