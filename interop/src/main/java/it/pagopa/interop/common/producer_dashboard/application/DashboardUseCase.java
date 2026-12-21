package it.pagopa.interop.common.producer_dashboard.application;

import it.pagopa.interop.common.producer_dashboard.domain.*;
import it.pagopa.interop.common.kernel.context.AuthSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class DashboardUseCase {
    private final DashboardGateway gateway;
    private final AuthSession session;

    public DashboardScopeCounts scopeCounts(it.pagopa.interop.common.kernel.domain.Tenant producer) {
        session.set(producer);
        return gateway.scopeCounts(producer.getOrganizationId());
    }

    public DashboardSnapshot consult(DashboardQuery query) {
        session.set(query.producer());
        DashboardSnapshot result = gateway.consult(query);
        validatePage(query, result);
        return result;
    }

    public void verify(DashboardQuery query, boolean allPages, java.util.function.Consumer<DashboardSnapshot> assertion) {
        session.set(query.producer());
        gateway.verify(query, result -> {
            validatePage(query, result);
            if (allPages && query.section().paginated()) {
                List<DashboardValues> rows = new ArrayList<>(result.rows());
                for (int offset = query.offset() + query.limit(); offset < result.totalCount(); offset += query.limit()) {
                    DashboardSnapshot page = consult(query.withOffset(offset));
                    assertThat(page.totalCount()).as("Stable pagination total").isEqualTo(result.totalCount());
                    rows.addAll(page.rows());
                }
                assertion.accept(new DashboardSnapshot(result.indicators(), rows, result.offset(), result.limit(),
                        result.totalCount(), result.otherVersions(), result.distribution()));
            } else assertion.accept(result);
        });
    }

    private void validatePage(DashboardQuery query, DashboardSnapshot result) {
        if (query.section().paginated()) {
            assertThat(result.offset()).as("Dashboard offset").isEqualTo(query.offset());
            assertThat(result.limit()).as("Dashboard limit").isEqualTo(query.limit());
            assertThat(result.totalCount()).isNotNull().isGreaterThanOrEqualTo(0);
            int expected = Math.max(0, Math.min(query.limit(), result.totalCount() - query.offset()));
            assertThat(result.rows()).as("Dashboard page size").hasSize(expected);
        }
    }

    public List<DashboardValues> allRows(DashboardQuery query) {
        if (!query.section().paginated()) throw new IllegalArgumentException("Not a paginated section");
        List<DashboardValues> result = new ArrayList<>();
        int offset = 0;
        int total = -1;
        do {
            DashboardSnapshot page = consult(query.withOffset(offset));
            if (total < 0) total = page.totalCount();
            assertThat(page.totalCount()).as("Stable pagination total").isEqualTo(total);
            result.addAll(page.rows());
            offset = Math.addExact(offset, query.limit());
        } while (offset < total);
        return List.copyOf(result);
    }
}
