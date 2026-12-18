package it.pagopa.interop.common.kernel.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import static it.pagopa.interop.common.kernel.domain.TenantKind.*;

@RequiredArgsConstructor
@Getter
public enum Tenant {
    AGID(
            PA,
            "AgID",
            "AgID",
            UUID.fromString("0e9e2dab-2e93-4f24-ba59-38d9f11198ca"),
            UUID.fromString("83e6fc9d-7f60-4a62-8cec-785524b6a0a5"),
            "IPA",
            "agid"
    ),
    COMUNE_DI_MILANO(
            PA,
            "Comune di Milano",
            "Comune di Milano",
            UUID.fromString("e79a24cd-8edc-441e-ae8d-e87c3aea0059"),
            UUID.fromString("026e8c72-7944-4dcd-8668-f596447fec6d"),
            "IPA",
            "c_f205"
    ),
    COMUNE_DI_POZZALLO(
            PA,
            "Comune di Pozzallo",
            "Comune di Pozzallo",
            UUID.fromString("80bc8c2a-0f36-47b5-9b7f-7b74c73d2b20"),
            UUID.fromString("0294041f-e0f8-451e-a21e-bc4aa4f6a8ca"),
            "IPA",
            "c_g953"
    ),
    COMUNE_DI_COMUN_NUOVO(
            PA,
            "Comune di Comun Nuovo",
            "Comune di Comun Nuovo",
            UUID.fromString("951cc51a-1dba-42e0-a7d8-41f80bd045b9"),
            UUID.fromString("88547b14-b004-473c-a4ee-5a732cd92dbb"),
            "IPA",
            "c_c937"
    ),
    PAGO_PA(
            GSP,
            "PagoPA",
            "PagoPA",
            UUID.fromString("69e2865e-65ab-4e48-a638-2037a9ee2ee7"),
            UUID.fromString("1962d21c-c701-4805-93f6-53a877898756"),
            "IPA",
            "5N2TR557"
    ),
    KYMA(
            GSP,
            "KYMA MOBILITA' S.P.A.",
            "Kyma",
            UUID.fromString("f6e264d2-e1bc-4e8a-be54-5c05b4ea6e45"),
            UUID.fromString("037be1b6-6229-4abf-ab68-f433a5dce0f9"),
            "IPA",
            "amata"
    ),
    SOGECAP(
            PRIVATE,
            "SOGECAP",
            "Sogecap",
            UUID.fromString("a7a87b2c-5742-43fb-a847-6304bb0414b4"),
            UUID.fromString("335a4117-5044-4d28-9473-70b74d3bf072"),
            "IVASS",
            "07160010968"
    ),
    SOGESSUR(
            PRIVATE,
            "SOGESSUR SOCIETE' ANONYME",
            "Sogessur",
            UUID.fromString("4c193f7f-40ac-4754-9bb3-7c99c4f38a4a"),
            UUID.fromString("5a4e32bf-3c3d-4a5f-b5ba-1ea105e95f51"),
            "PDND_INFOCAMERE",
            "07420570967"
    ),
    MINISTERO_DELL_INTERNO(
            PA,
            "Ministero dell'Interno",
            "Ministero dell'Interno",
            UUID.fromString("68fad5f6-6284-4a3c-9fab-a85436ddfb6e"),
            UUID.fromString("f668d0aa-ce8b-4aac-aaa9-3cec5da92ee0"),
            "IPA",
            "m_it"
    ),
    COMANDO_VVF_DI_RIETI(
            PA,
            "Comando VVF di Rieti",
            "Comando VVF di Rieti",
            UUID.fromString("a3e55f11-da1f-43d0-9b8e-f7b6a7332e66"),
            UUID.fromString("847fb225-a412-4c86-bd8e-b74659416bbe"),
            "IPA",
            "A75921C"
    ),
    COMANDO_VVF_DI_RIETI_COORDINAMENTO_AREE_AMMINISTRATIVO_CONTABILI(
            PA,
            "Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili",
            "Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili",
            UUID.fromString("3f521cc5-88cb-4627-96ee-66c0867240c9"),
            UUID.fromString("af6d3cc8-8b13-426a-a385-258221bb017d"),
            "IPA",
            "QT5A0O"
    ),
    UFFICIO_III_STAFF_RELAZIONI_INTERNAZIONALI(
            PA,
            "Ufficio III Staff Relazioni Internazionali",
            "Ufficio III Staff Relazioni Internazionali",
            UUID.fromString("0b73ba6c-1386-4057-b317-97853ee49ebe"),
            UUID.fromString("17861341-6a5a-4946-a3db-e9de2fb96ae9"),
            "IPA",
            "AQ6L86"
    ),
    UFFICIO_COMMISSARIO_STRAORDINARIO_DEL_GOVERNO_COORDINAMENTO_INIZIATIVE_ANTIRACKET_E_ANTIUSURA(
            PA,
            "Ufficio Commissario Straordinario del Governo Coordinamento iniziative antiracket e antiusura",
            "Ufficio Commissario Straordinario del Governo Coordinamento iniziative antiracket e antiusura",
            UUID.fromString("fe9d0641-21e9-42c3-91d5-2bb16f526a79"),
            UUID.fromString("6c4d995d-f310-4135-b101-1cd72bc4c7c4"),
            "IPA",
            "A39D622"
    ),
    UFFICIO_DEL_COMMISSARIO_ANTIRACKET_ED_USURA(
            PA,
            "Ufficio del Commissario Antiracket ed Usura",
            "Ufficio del Commissario Antiracket ed Usura",
            UUID.fromString("e63f8352-3b3d-4286-ab1e-1b05d5ef00fd"),
            UUID.fromString("b1ed27bf-afe7-44a3-a58e-28fbf0a4c8a8"),
            "IPA",
            "17Q1F5"
    ),
    DLCI_UFFICIO_COMMISSARIO_GOVERNO_ANTIRACKET_ANTIUSURA(
            PA,
            "DLCI Ufficio Commissario Governo antiracket antiusura",
            "DLCI Ufficio Commissario Governo antiracket antiusura",
            UUID.fromString("0db739ae-6301-4c18-a60b-aab4f40a4258"),
            UUID.fromString("4e7f4937-691e-4976-a506-7dd82a6b2444"),
            "IPA",
            "NXX0NS"
    );

    private final TenantKind tenantType;
    private final String name;
    private final String alias;
    private final UUID organizationId;
    private final UUID selfcareId;
    private final String externalIdOrigin;
    private final String externalIdValue;

    public static Tenant fromOrganizationId(UUID organizationId) {
        for (Tenant tenant : Tenant.values()) {
            if (organizationId != null && organizationId.equals(tenant.getOrganizationId())) {
                return tenant;
            }
        }
        throw new IllegalArgumentException("No enum constant for organizationId " + organizationId);
    }

    public static Tenant fromSelfcareId(UUID selfcareId) {
        for (Tenant tenant : Tenant.values()) {
            if (selfcareId != null && selfcareId.equals(tenant.getSelfcareId())) {
                return tenant;
            }
        }
        throw new IllegalArgumentException("No enum constant for selfcareId " + selfcareId);
    }

    public static Tenant fromName(String name) {
        for (Tenant tenant : Tenant.values()) {
            if (tenant.getName().equalsIgnoreCase(name)) {
                return tenant;
            }
        }
        throw new IllegalArgumentException("No enum constant for name " + name);
    }

    public static Tenant fromTenantType(TenantKind tenantType) {
        for (Tenant tenant : Tenant.values()) {
            if (tenant.getTenantType() == tenantType) {
                return tenant;
            }
        }
        throw new IllegalArgumentException("No enum constant for tenantType " + tenantType);
    }

    public static Tenant fromAlias(String alias) {
        for (Tenant tenant : Tenant.values()) {
            if (tenant.getAlias().equalsIgnoreCase(alias)) {
                return tenant.requireConfigured();
            }
        }
        throw new IllegalArgumentException("No enum constant for alias " + alias);
    }

    static UUID configuredUuid(String key) {
        String value = System.getProperty(key);
        return value == null || value.isBlank() ? null : UUID.fromString(value);
    }

    public Tenant requireConfigured() {
        if (organizationId == null || selfcareId == null || externalIdOrigin == null || externalIdValue == null) {
            throw new IllegalStateException("Missing tenant configuration for " + alias + "; see qa.dashboard.* properties");
        }
        return this;
    }
}
