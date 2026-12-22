package it.pagopa.interop.suite.contract.mock;

import java.util.UUID;

/** Stable synthetic identifiers used by the default payloads; override them per scenario as needed. */
public final class MockIds {

    private MockIds() {}

    public static final UUID AGREEMENT_ID = UUID.fromString("19941000-0000-4000-8000-000000000001");
    public static final UUID ESERVICE_ID = UUID.fromString("19941000-0000-4000-8000-000000000002");
    public static final UUID DESCRIPTOR_V1_ID = UUID.fromString("19941000-0000-4000-8000-000000000003");
    public static final UUID DESCRIPTOR_V2_ID = UUID.fromString("19941000-0000-4000-8000-000000000004");
    public static final UUID INTERFACE_V1_ID = UUID.fromString("19941000-0000-4000-8000-000000000005");
    public static final UUID INTERFACE_V2_ID = UUID.fromString("19941000-0000-4000-8000-000000000006");
}
