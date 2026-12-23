package it.pagopa.interop.web.organization_profile.infrastructure.page;

import it.frontend.e2e.framework.annotation.location.web.Url;
import it.frontend.e2e.framework.annotation.selector.XPath;
import it.frontend.e2e.framework.core.capability.core.Gettable.FindPolicy;
import it.frontend.e2e.framework.web.domain.Page;
import it.pagopa.infrastructure.suit.component.base.Label;
import it.pagopa.interop.web.infrastructure.config.suit.component.Breadcrumbs;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryAttributesSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryContactsSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.OrganizationRegistryGeneralInfoSection;
import it.pagopa.interop.web.organization_profile.infrastructure.page.component.UpdatePartyMailDrawer;
import it.pagopa.utils.async.PollingUtils;

@Url("${interop.web.base-url}/aderente/anagrafica")
public interface OrganizationRegistryPage extends Page {

    Breadcrumbs breadcrumbs();

    @XPath(".//h1")
    Label title();

    OrganizationRegistryGeneralInfoSection generalInfoSection();

    OrganizationRegistryContactsSection contactsSection();

    OrganizationRegistryAttributesSection attributesSection();

    UpdatePartyMailDrawer updatePartyMailDrawer();

    @Override
    default void assertLoaded() {
        PollingUtils.pollUntil(
                () -> "Profilo ente/Informazioni e attributi".equals(breadcrumbs().getPath())
                        && title().exists(FindPolicy.VISIBLE)
                        && !title().read().isBlank()
                        && generalInfoSection().exists(FindPolicy.VISIBLE)
                        && contactsSection().exists(FindPolicy.VISIBLE)
                        && attributesSection().exists(FindPolicy.VISIBLE),
                isLoaded -> isLoaded,
                "Organization registry page did not load within the expected time"
        );
    }
}
