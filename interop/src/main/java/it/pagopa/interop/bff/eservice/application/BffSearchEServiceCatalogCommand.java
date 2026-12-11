package it.pagopa.interop.bff.eservice.application;

import it.pagopa.interop.common.eservice.application.command.SearchEServiceCatalogCommand;
import it.pagopa.interop.common.eservice.domain.EServiceCatalogSortBy;
import it.pagopa.interop.common.eservice.domain.EServiceCatalogRequesterDelegationRole;
import it.pagopa.interop.common.eservice.domain.EServiceMode;
import it.pagopa.interop.common.tenant.domain.TenantCategory;
import it.pagopa.interop.generated.openapi.clients.bff.model.EServiceProducerCategory;
import it.pagopa.interop.generated.openapi.clients.bff.model.CatalogFilterPayload;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class BffSearchEServiceCatalogCommand implements SearchEServiceCatalogCommand {
    private final CatalogFilterPayload bffPayload = new CatalogFilterPayload();

    @Override
    public SearchEServiceCatalogCommand onlyTemplateInstances(Boolean value) {
        bffPayload.setOnlyTemplateInstances(value);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand templateId(UUID templateId) {
        bffPayload.setTemplateId(templateId);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand groupByTemplate(Boolean groupByTemplate) {
        bffPayload.setGroupByTemplate(groupByTemplate);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand keyword(String keyword) {
        bffPayload.setKeyword(keyword);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand onlyActiveEservices(Boolean onlyActiveEservices) {
        bffPayload.setOnlyActiveEservices(onlyActiveEservices);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand availableForRequester(Boolean value) {
        bffPayload.setAvailableForRequester(value);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand subscribedByRequester(Boolean value) {
        bffPayload.setSubscribedByRequester(value);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand requesterDelegationRoles(
            List<EServiceCatalogRequesterDelegationRole> roles
    ) {
        throw new UnsupportedOperationException("Requester delegation roles are not supported in 2.24.0-RC2 BFF API");
//        bffPayload.setRequesterDelegationRoles(roles.stream()
//                .map(role -> it.pagopa.interop.generated.openapi.clients.bff.model.RequesterDelegationRole
//                        .valueOf(role.name()))
//                .toList());
    }

    @Override
    public SearchEServiceCatalogCommand hasLinkedPurposeTemplates(Boolean value) {
        bffPayload.setHasLinkedPurposeTemplates(value);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand mode(EServiceMode mode) {
        bffPayload.setMode(mode == null ? null
                : it.pagopa.interop.generated.openapi.clients.bff.model.EServiceMode.valueOf(mode.name()));
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand asyncExchange(Boolean asyncExchange) {
        bffPayload.setAsyncExchange(asyncExchange);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand onlySignalHubEnabled(Boolean onlySignalHubEnabled) {
        bffPayload.setOnlySignalHubEnabled(onlySignalHubEnabled);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand sortBy(EServiceCatalogSortBy sortBy) {
        bffPayload.setSortBy(sortBy == null ? null
                : it.pagopa.interop.generated.openapi.clients.bff.model.EServiceSortBy.valueOf(sortBy.name()));
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand producersIds(List<UUID> producersIds) {
        bffPayload.setProducersIds(List.copyOf(producersIds));
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand producerCategories(List<TenantCategory> categories) {
        bffPayload.setProducerCategories(categories.stream()
                .map(category -> EServiceProducerCategory.valueOf(category.name()))
                .toList());
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand offset(Integer offset) {
        if (offset == null || offset < 0) {
            throw new IllegalArgumentException("Catalog offset must be at least 0");
        }
        bffPayload.setOffset(offset);
        return this;
    }

    @Override
    public SearchEServiceCatalogCommand limit(Integer limit) {
        if (limit == null || limit < 1 || limit > 200) {
            throw new IllegalArgumentException("Catalog limit must be between 1 and 200");
        }
        bffPayload.setLimit(limit);
        return this;
    }

    @Override
    public Integer getOffset() {
        return bffPayload.getOffset();
    }

    @Override
    public Integer getLimit() {
        return bffPayload.getLimit();
    }

}
