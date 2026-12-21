package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.base.FormHelperText;
import it.pagopa.infrastructure.suit.component.mui.TextField;

/**
 * Estensione di {@link TextField} compatibile con componenti MUI Italia / {@code RHFNewTextField}
 * che renderizzano {@code MuiFormHelperText-root} come {@code <p>} o {@code <span>}.
 */
public interface MuiFormTextField extends TextField {

    @Override
    @XPath(".//following::*[contains(@class, 'MuiFormHelperText-root')]")
    FormHelperText helperText();
}

