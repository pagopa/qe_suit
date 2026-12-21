package it.pagopa.interop.web.purpose_template.infrastructure.page.component;

import it.frontend.e2e.framework.annotation.selector.XPath;
import it.pagopa.infrastructure.suit.component.mui.Button;
import it.pagopa.infrastructure.suit.component.mui.Drawer;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.utils.async.PollingUtils;

@XPath("//div[contains(@class, 'MuiDrawer-root') and @role='presentation' and not(@aria-hidden='true')]")
public interface PurposeTemplateUpdateMetadataDrawer extends Drawer {

    @Override
    @XPath(".//button[@aria-label='Chiudi il drawer']")
    Button closeButton();

    @XPath(".//*[self::h5 or self::h6][contains(@class, 'MuiTypography-')]")
    Label drawerTitle();

    @XPath(".//p[contains(@class, 'MuiTypography-body2') or contains(@class, 'MuiTypography-body1')][1]")
    Label drawerDescription();

    @XPath(".//*[@id='name']")
    MuiFormTextField nameField();

    @XPath(".//*[@id='description']")
    MuiFormTextField descriptionField();

    @XPath(".//*[@id='target']")
    MuiFormTextField targetField();

    @XPath(".//button[normalize-space()='Salva modifiche']")
    Button saveEditsButton();

    default void awaitOpened() {
        PollingUtils.pollUntil(
                () -> this.exists(FindPolicy.VISIBLE) && drawerTitle().exists(FindPolicy.VISIBLE),
                opened -> opened,
                "UpdateMetadataDrawer did not open within the expected time"
        );
    }

    default void awaitClosed() {
        PollingUtils.pollUntil(
                () -> !this.exists(FindPolicy.VISIBLE),
                closed -> closed,
                "UpdateMetadataDrawer did not close within the expected time"
        );
    }
}

