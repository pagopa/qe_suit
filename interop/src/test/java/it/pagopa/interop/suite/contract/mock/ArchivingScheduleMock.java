package it.pagopa.interop.suite.contract.mock;

import it.pagopa.interop.generated.openapi.clients.bff.model.ArchivingSchedule;
import it.pagopa.interop.generated.openapi.clients.bff.model.GracePeriodDays;

/** Archiving schedule defaults; scope and dates remain explicit scenario choices. */
public class ArchivingScheduleMock extends ArchivingSchedule {

    public ArchivingScheduleMock() {
        gracePeriodDays(GracePeriodDays.fromValue(60));
    }
}
