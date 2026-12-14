package it.pagopa.interop.common.infrastructure.cucumber.parameter_type;

import io.cucumber.java.ParameterType;
import it.pagopa.interop.common.client.domain.ClientKind;
import it.pagopa.interop.common.delegation.domain.DelegationState;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.KeyRegistrationMaterial;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.TenantKind;
import it.pagopa.interop.common.kernel.domain.UserRole;
import it.pagopa.interop.common.purpose.domain.PurposeVersionState;
import it.pagopa.interop.m2m.kernel.domain.M2MRole;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CommonParameterTypes {

    @ParameterType("admin|ADMIN|api|API|security|SECURITY|support|SUPPORT|API,SECURITY|api,security|reviewer|REVIEWER|viewer|VIEWER")
    public UserRole userRole(String name) {
        return UserRole.fromName(name);
    }

    @ParameterType("M2M_ADMIN|M2M")
    public M2MRole userM2MRole(String name) {
        return M2MRole.valueOf(name);
    }

    @ParameterType("AgID|Comune di Milano|Comune di Pozzallo|Comune di Comun Nuovo|PagoPA|Kyma|Sogecap|Sogessur|Ministero dell'Interno|Comando VVF di Rieti|Comando VVF di Rieti - Coordinamento Aree Amministrativo-Contabili|Ufficio III Staff Relazioni Internazionali|Ufficio Commissario Straordinario del Governo Coordinamento iniziative antiracket e antiusura|Ufficio del Commissario Antiracket ed Usura|DLCI Ufficio Commissario Governo antiracket antiusura")
    public Tenant tenant(String tenant) {
        return Tenant.fromAlias(tenant);
    }

    @ParameterType("GSP|PA|PRIVATE")
    public TenantKind tenantKind(String kind) {
        return TenantKind.valueOf(kind);
    }

    @ParameterType("BFF|bff")
    public Channel channel(String channel) {
        return Channel.valueOf(channel.toUpperCase());
    }

    @ParameterType("CONSUMER|Consumer|consumer|API|Api|api")
    public ClientKind clientType(String type) {
        return ClientKind.valueOf(type.toUpperCase());
    }

    @ParameterType("DRAFT|WAITING_FOR_APPROVAL|ACTIVE|SUSPENDED|ARCHIVED|REJECTED")
    public PurposeVersionState purposeState(String name) {
        return PurposeVersionState.valueOf(name.toUpperCase());
    }

    @ParameterType("ACTIVE|WAITING_FOR_APPROVAL|WAITING FOR APPROVAL")
    public DelegationState delegationState(String name) {
        return DelegationState.valueOf(name.replace(' ', '_'));
    }

    @ParameterType("sincrono|asincrono")
    public Boolean asyncExchange(String name) {
        return "asincrono".equals(name);
    }

    @ParameterType("chiave-privata-effimera-pem|certificato-x509|due-chiavi-pubbliche-pem|pem-incompleto|ec-pubblica|rsa-pubblica-1024-bit|rsa-pubblica-gi\u00e0-registrata|rsa-pubblica-valida")
    public KeyRegistrationMaterial keyRegistrationMaterial(String name) {
        return switch (name) {
            case "chiave-privata-effimera-pem" -> KeyRegistrationMaterial.PRIVATE_KEY;
            case "certificato-x509" -> KeyRegistrationMaterial.CERTIFICATE;
            case "due-chiavi-pubbliche-pem" -> KeyRegistrationMaterial.MULTIPLE_PUBLIC_KEYS;
            case "pem-incompleto" -> KeyRegistrationMaterial.INCOMPLETE_PEM;
            case "ec-pubblica" -> KeyRegistrationMaterial.EC_PUBLIC_KEY;
            case "rsa-pubblica-1024-bit" -> KeyRegistrationMaterial.RSA_1024_PUBLIC_KEY;
            case "rsa-pubblica-gi\u00e0-registrata" -> KeyRegistrationMaterial.REGISTERED_PUBLIC_KEY;
            case "rsa-pubblica-valida" -> KeyRegistrationMaterial.VALID_PUBLIC_KEY;
            default -> throw new IllegalArgumentException("Unknown key registration material: " + name);
        };
    }
}
